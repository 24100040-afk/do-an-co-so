package com.phenikaa.cse702051.medbook.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.phenikaa.cse702051.medbook.dto.ChangePasswordRequest;
import com.phenikaa.cse702051.medbook.dto.LoginRequest;
import com.phenikaa.cse702051.medbook.dto.LoginResponse;
import com.phenikaa.cse702051.medbook.dto.RegisterRequest;
import com.phenikaa.cse702051.medbook.dto.RegisterResponse;
import com.phenikaa.cse702051.medbook.exception.AccountLockedException;
import com.phenikaa.cse702051.medbook.exception.ApiException;
import com.phenikaa.cse702051.medbook.exception.ConflictException;
import com.phenikaa.cse702051.medbook.exception.FieldValidationException;
import com.phenikaa.cse702051.medbook.exception.ForbiddenException;
import com.phenikaa.cse702051.medbook.exception.TooManyRequestsException;
import com.phenikaa.cse702051.medbook.exception.UnauthorizedException;
import com.phenikaa.cse702051.medbook.model.Doctor;
import com.phenikaa.cse702051.medbook.model.Patient;
import com.phenikaa.cse702051.medbook.model.Role;
import com.phenikaa.cse702051.medbook.model.User;
import com.phenikaa.cse702051.medbook.model.User2fa;
import com.phenikaa.cse702051.medbook.model.UserRole;
import com.phenikaa.cse702051.medbook.model.UserRoleId;
import com.phenikaa.cse702051.medbook.repository.DoctorRepository;
import com.phenikaa.cse702051.medbook.repository.PatientRepository;
import com.phenikaa.cse702051.medbook.repository.RoleRepository;
import com.phenikaa.cse702051.medbook.repository.User2faRepository;
import com.phenikaa.cse702051.medbook.repository.UserRepository;
import com.phenikaa.cse702051.medbook.repository.UserRoleRepository;
import com.phenikaa.cse702051.medbook.security.CurrentUser;
import com.phenikaa.cse702051.medbook.security.CurrentUserService;
import com.phenikaa.cse702051.medbook.security.LoginRateLimiter;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Tên đăng nhập/email hoặc mật khẩu không chính xác!";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PatientService patientService;
    private final PasswordEncoder passwordEncoder;
    private final LoginSessionService loginSessions;
    private final AuditLogService auditLogService;
    private final CurrentUserService currentUserService;
    private final LoginRateLimiter loginRateLimiter;
    private final User2faRepository user2faRepository;
    private final TwoFactorService twoFactorService;
    private final int maxFailedLogins;
    private final int lockMinutes;

    private volatile String dummyHash;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            PatientService patientService,
            PasswordEncoder passwordEncoder,
            LoginSessionService loginSessions,
            AuditLogService auditLogService,
            CurrentUserService currentUserService,
            LoginRateLimiter loginRateLimiter,
            User2faRepository user2faRepository,
            TwoFactorService twoFactorService,
            @Value("${medbook.security.max-failed-logins:5}") int maxFailedLogins,
            @Value("${medbook.security.lock-minutes:15}") int lockMinutes) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.patientService = patientService;
        this.passwordEncoder = passwordEncoder;
        this.loginSessions = loginSessions;
        this.auditLogService = auditLogService;
        this.currentUserService = currentUserService;
        this.loginRateLimiter = loginRateLimiter;
        this.user2faRepository = user2faRepository;
        this.twoFactorService = twoFactorService;
        this.maxFailedLogins = maxFailedLogins;
        this.lockMinutes = lockMinutes;
    }

    @Transactional
    public RegisterResponse registerPatient(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail() == null || request.getEmail().isBlank()
                ? null
                : request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Tên đăng nhập '" + username + "' đã được sử dụng!");
        }

        if (email != null && userRepository.existsByEmail(email)) {
            throw new ConflictException("Email '" + email + "' đã được đăng ký tài khoản khác!");
        }

        LocalDateTime now = LocalDateTime.now();
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .username(username)
                .passwordHash(encodedPassword)
                .fullName(request.getFullName().trim())
                .email(email)
                .phone(request.getPhone() != null ? request.getPhone().trim() : null)
                .status("ACTIVE")
                .createdAt(now)
                .updatedAt(now)
                .build();
        user = userRepository.save(user);

        Role patientRole = roleRepository.findByCode("PATIENT")
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .code("PATIENT")
                        .name("Bệnh nhân")
                        .description("Người bệnh đăng ký khám")
                        .createdAt(now)
                        .build()));

        UserRole userRole = UserRole.builder()
                .id(new UserRoleId(user.getId(), patientRole.getId()))
                .user(user)
                .role(patientRole)
                .createdAt(now)
                .build();
        userRoleRepository.save(userRole);

        Patient patient = patientService.createForNewUser(user, request);

        return RegisterResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role("PATIENT")
                .patientId(patient.getId())
                .patientCode(patient.getPatientCode())
                .message("Đăng ký tài khoản bệnh nhân thành công!")
                .build();
    }

    @Transactional(noRollbackFor = ApiException.class)
    public LoginResponse login(LoginRequest request) {
        String input = request.getUsernameOrEmail().trim();
        LocalDateTime now = LocalDateTime.now();

        long retryAfter = loginRateLimiter.retryAfterSeconds(loginRateLimiter.currentClient());
        if (retryAfter > 0) {
            throw new TooManyRequestsException("Bạn đã đăng nhập sai quá nhiều lần. Vui lòng thử lại sau "
                    + Math.max(1, (retryAfter + 59) / 60) + " phút!", retryAfter);
        }

        Optional<User> found = userRepository.findByUsername(input)
                .or(() -> userRepository.findByEmail(input.toLowerCase(Locale.ROOT)));

        if (found.isEmpty()) {
            passwordEncoder.matches(request.getPassword(), dummyHash());
            auditLoginFailure(null, input, "USER_NOT_FOUND");
            throw new UnauthorizedException(INVALID_CREDENTIALS);
        }

        User user = found.get();

        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            auditLoginFailure(user, input, "TEMPORARILY_LOCKED");
            throw new AccountLockedException(lockedMessage(user.getLockedUntil(), now), user.getLockedUntil());
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw failedAttempt(user, input, now);
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            auditLoginFailure(user, input, "ACCOUNT_DISABLED");
            throw new AccountLockedException(
                    "Tài khoản '" + user.getUsername() + "' đã bị khóa. Vui lòng liên hệ quản trị viên!", null);
        }

        List<String> roleCodes = userRoleRepository.findByUserIdWithRole(user.getId()).stream()
                .map(userRole -> userRole.getRole().getCode())
                .toList();
        if (roleCodes.isEmpty()) {
            auditLoginFailure(user, input, "NO_ROLE");
            throw new ForbiddenException("Tài khoản chưa được gán vai trò nào. Vui lòng liên hệ quản trị viên!");
        }

        // Kiểm tra 2FA / OTP nếu tài khoản đã kích hoạt
        Optional<User2fa> twoFactorOpt = user2faRepository.findByUserId(user.getId());
        if (twoFactorOpt.isPresent() && twoFactorOpt.get().isEnabled()) {
            String otpCode = request.getOtpCode();
            if (otpCode == null || otpCode.isBlank()) {
                throw new UnauthorizedException("Tài khoản đã bật 2FA. Vui lòng nhập mã OTP 6 chữ số!");
            }
            if (!twoFactorService.verifyTotp(twoFactorOpt.get().getSecretKey(), otpCode.trim())) {
                auditLoginFailure(user, input, "INVALID_2FA_OTP");
                throw new UnauthorizedException("Mã OTP 6 chữ số không chính xác hoặc đã hết hạn!");
            }
        }

        user.setFailedLoginCount(0);
        user.setLockedUntil(null);
        user.setUpdatedAt(now);
        userRepository.save(user);

        Long patientId = patientRepository.findByUserId(user.getId()).map(Patient::getId).orElse(null);
        Long doctorId = doctorRepository.findByUserId(user.getId()).map(Doctor::getId).orElse(null);

        var issued = loginSessions.createTokens(user.getId());

        auditLogService.recordInCurrentTransaction(AuditEvent.of(AuditActions.LOGIN_SUCCESS, AuditActions.ENTITY_USERS, user.getId())
                .byActor(user.getId())
                .with("username", user.getUsername())
                .with("roles", roleCodes));

        return LoginResponse.builder()
                .token(issued.token())
                .tokenType("Bearer")
                .expiresAt(issued.expiresAt())
                .refreshToken(issued.refreshToken())
                .refreshExpiresAt(issued.refreshExpiresAt())
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(roleCodes)
                .patientId(patientId)
                .doctorId(doctorId)
                .message("Đăng nhập thành công!")
                .build();
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        CurrentUser current = currentUserService.requireCurrentUser();
        User user = userRepository.findByIdForUpdate(current.userId())
                .orElseThrow(() -> new UnauthorizedException("Phiên đăng nhập không còn hợp lệ!"));

        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new FieldValidationException("oldPassword", "Mật khẩu cũ không đúng");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new FieldValidationException("newPassword", "Mật khẩu mới phải khác mật khẩu cũ");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        auditLogService.recordInCurrentTransaction(AuditEvent.of(AuditActions.PASSWORD_CHANGED, AuditActions.ENTITY_USERS, user.getId())
                .byActor(user.getId()));
    }

    private ApiException failedAttempt(User user, String input, LocalDateTime now) {
        int failed = user.getFailedLoginCount() + 1;
        user.setUpdatedAt(now);

        if (failed >= maxFailedLogins) {
            LocalDateTime until = now.plusMinutes(lockMinutes);
            user.setLockedUntil(until);
            user.setFailedLoginCount(0);
            userRepository.save(user);

            auditLoginFailure(user, input, "WRONG_PASSWORD");
            auditLogService.recordInCurrentTransaction(AuditEvent.of(AuditActions.ACCOUNT_LOCKED, AuditActions.ENTITY_USERS, user.getId())
                    .with("username", user.getUsername())
                    .with("lockedUntil", until.toString())
                    .with("lockMinutes", lockMinutes));
            return new AccountLockedException(lockedMessage(until, now), until);
        }

        user.setFailedLoginCount(failed);
        userRepository.save(user);
        auditLoginFailure(user, input, "WRONG_PASSWORD");
        return new UnauthorizedException(INVALID_CREDENTIALS);
    }

    private void auditLoginFailure(User user, String input, String reason) {
        auditLogService.recordInCurrentTransaction(AuditEvent.of(AuditActions.LOGIN_FAILED, AuditActions.ENTITY_USERS,
                user == null ? null : user.getId())
                .with("username", input)
                .with("reason", reason));
        if (loginRateLimiter.recordFailure(loginRateLimiter.currentClient())) {
            auditLogService.recordInCurrentTransaction(AuditEvent.of(AuditActions.LOGIN_RATE_LIMITED,
                    AuditActions.ENTITY_USERS, user == null ? null : user.getId())
                    .with("username", input));
        }
    }

    private String lockedMessage(LocalDateTime until, LocalDateTime now) {
        long minutes = Math.max(1, Duration.between(now, until).plusSeconds(59).toMinutes());
        return "Tài khoản tạm thời bị khóa do đăng nhập sai nhiều lần. Vui lòng thử lại sau " + minutes + " phút!";
    }

    private String dummyHash() {
        String hash = dummyHash;
        if (hash == null) {
            hash = passwordEncoder.encode("medbook-timing-equalizer");
            dummyHash = hash;
        }
        return hash;
    }
}