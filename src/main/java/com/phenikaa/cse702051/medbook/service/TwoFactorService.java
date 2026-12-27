package com.phenikaa.cse702051.medbook.service;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.phenikaa.cse702051.medbook.exception.BadRequestException;
import com.phenikaa.cse702051.medbook.exception.ResourceNotFoundException;
import com.phenikaa.cse702051.medbook.model.User;
import com.phenikaa.cse702051.medbook.model.User2fa;
import com.phenikaa.cse702051.medbook.repository.User2faRepository;
import com.phenikaa.cse702051.medbook.repository.UserRepository;

@Service
public class TwoFactorService {

    private static final String BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final int SECRET_BYTES = 20;
    private static final int TIME_STEP_SECONDS = 30;
    private static final int OTP_DIGITS = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final User2faRepository user2faRepository;
    private final UserRepository userRepository;

    public TwoFactorService(User2faRepository user2faRepository, UserRepository userRepository) {
        this.user2faRepository = user2faRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStatus(Long userId) {
        boolean enabled = user2faRepository.existsByUserIdAndEnabledTrue(userId);
        return Map.of(
                "enabled", enabled,
                "method", "TOTP");
    }

    @Transactional
    public Map<String, Object> setup(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản người dùng."));

        String secret = generateBase32Secret();
        User2fa entity = user2faRepository.findByUserId(userId)
                .orElseGet(() -> User2fa.builder().user(user).method("TOTP").build());

        entity.setSecretKey(secret);
        entity.setEnabled(false);
        user2faRepository.save(entity);

        String issuer = "MedBook";
        String account = user.getUsername();
        String otpAuthUrl = "otpauth://totp/" + issuer + ":" + account
                + "?secret=" + secret + "&issuer=" + issuer + "&digits=" + OTP_DIGITS + "&period=" + TIME_STEP_SECONDS;

        return Map.of(
                "secretKey", secret,
                "otpAuthUrl", otpAuthUrl,
                "enabled", false);
    }

    @Transactional
    public Map<String, Object> enable(Long userId, String code) {
        User2fa entity = user2faRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Vui lòng tạo mã thiết lập 2FA trước khi kích hoạt."));

        if (entity.getSecretKey() == null || !verifyTotp(entity.getSecretKey(), code)) {
            throw new BadRequestException("Mã OTP 6 chữ số không chính xác hoặc đã hết hạn.");
        }

        entity.setEnabled(true);
        user2faRepository.save(entity);

        return Map.of(
                "enabled", true,
                "message", "Đã bật xác thực 2 lớp (2FA) thành công.");
    }

    @Transactional
    public Map<String, Object> disable(Long userId, String code) {
        User2fa entity = user2faRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Tài khoản chưa bật xác thực 2 lớp."));

        if (!entity.isEnabled()) {
            throw new BadRequestException("Tài khoản chưa bật xác thực 2 lớp.");
        }
        if (entity.getSecretKey() == null || !verifyTotp(entity.getSecretKey(), code)) {
            throw new BadRequestException("Mã OTP 6 chữ số không chính xác hoặc đã hết hạn.");
        }

        entity.setEnabled(false);
        entity.setSecretKey(null);
        entity.setBackupCodes(null);
        user2faRepository.save(entity);

        return Map.of(
                "enabled", false,
                "message", "Đã tắt xác thực 2 lớp (2FA).");
    }

    public boolean verifyTotp(String base32Secret, String code) {
        if (code == null || !code.matches("\\d{6}")) {
            return false;
        }
        long currentCounter = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        byte[] key = decodeBase32(base32Secret);
        for (int i = -1; i <= 1; i++) {
            String expected = generateTotp(key, currentCounter + i);
            if (expected.equals(code)) {
                return true;
            }
        }
        return false;
    }

    private String generateBase32Secret() {
        byte[] bytes = new byte[SECRET_BYTES];
        RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        int buffer = 0;
        int bitsLeft = 0;
        for (byte b : bytes) {
            buffer = (buffer << 8) | (b & 0xFF);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                int index = (buffer >> (bitsLeft - 5)) & 0x1F;
                bitsLeft -= 5;
                sb.append(BASE32_ALPHABET.charAt(index));
            }
        }
        if (bitsLeft > 0) {
            int index = (buffer << (5 - bitsLeft)) & 0x1F;
            sb.append(BASE32_ALPHABET.charAt(index));
        }
        return sb.toString();
    }

    private byte[] decodeBase32(String input) {
        String clean = input.replaceAll("=", "").replaceAll("\\s+", "").toUpperCase();
        int buffer = 0;
        int bitsLeft = 0;
        byte[] out = new byte[(clean.length() * 5) / 8];
        int outPos = 0;
        for (char c : clean.toCharArray()) {
            int val = BASE32_ALPHABET.indexOf(c);
            if (val < 0) {
                throw new IllegalArgumentException("Base32 secret không hợp lệ.");
            }
            buffer = (buffer << 5) | val;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                out[outPos++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xFF);
                bitsLeft -= 8;
            }
        }
        return out;
    }

    private String generateTotp(byte[] key, long counter) {
        try {
            byte[] data = ByteBuffer.allocate(8).putLong(counter).array();
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);
            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24)
                    | ((hash[offset + 1] & 0xFF) << 16)
                    | ((hash[offset + 2] & 0xFF) << 8)
                    | (hash[offset + 3] & 0xFF);
            int otp = binary % (int) Math.pow(10, OTP_DIGITS);
            return String.format("%0" + OTP_DIGITS + "d", otp);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không thể tạo mã TOTP.", e);
        }
    }
}
