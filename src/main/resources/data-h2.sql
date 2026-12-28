-- Roles
INSERT INTO roles (id, code, name, description, created_at) VALUES
(1, 'PATIENT', 'Bệnh nhân', 'Người bệnh đăng ký khám', NOW()),
(2, 'DOCTOR', 'Bác sĩ', 'Bác sĩ khám chữa bệnh', NOW()),
(3, 'ADMIN', 'Quản trị viên', 'Quản trị hệ thống', NOW()),
(4, 'RECEPTIONIST', 'Lễ tân', 'Nhân viên tiếp đón tại quầy', NOW());

-- Specialties
INSERT INTO specialties (id, code, name, description, status, created_at, updated_at) VALUES
(1, 'NTQ', 'Nội tổng quát', 'Khám các bệnh lý nội khoa chung', 'ACTIVE', NOW(), NOW()),
(2, 'NK', 'Nhi khoa', 'Khám và điều trị bệnh cho trẻ em', 'ACTIVE', NOW(), NOW()),
(3, 'DL', 'Da liễu', 'Khám và điều trị các bệnh về da', 'ACTIVE', NOW(), NOW()),
(4, 'TM', 'Tim mạch', 'Khám và điều trị các bệnh lý tim mạch', 'ACTIVE', NOW(), NOW()),
(5, 'TMH', 'Tai mũi họng', 'Khám và điều trị các bệnh về tai mũi họng', 'ACTIVE', NOW(), NOW());

-- Users
INSERT INTO users (id, username, password_hash, full_name, email, phone, status, created_at, updated_at) VALUES
(1, 'admin1', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Lê Quản Trị', 'admin1@medbook.local', '0901234567', 'ACTIVE', NOW(), NOW()),
(2, 'doctor1', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Bác sĩ Lan', 'doctor1@medbook.local', '0912345678', 'ACTIVE', NOW(), NOW()),
(3, 'doctor2', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Bác sĩ Huy', 'doctor2@medbook.local', '0923456789', 'ACTIVE', NOW(), NOW()),
(4, 'patient1', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Nguyễn Minh An', 'patient1@medbook.local', '0934567890', 'ACTIVE', NOW(), NOW()),
(5, 'patient2', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Trần Gia Bình', 'patient2@medbook.local', '0945678901', 'ACTIVE', NOW(), NOW()),
(6, 'receptionist1', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Phạm Thu Hà', 'receptionist1@medbook.local', '0956789012', 'ACTIVE', NOW(), NOW()),
(7, 'doctor3', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Bác sĩ Thảo', 'doctor3@medbook.local', '0961234567', 'ACTIVE', NOW(), NOW()),
(8, 'doctor4', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Bác sĩ Minh', 'doctor4@medbook.local', '0972345678', 'ACTIVE', NOW(), NOW()),
(9, 'doctor5', '$2a$12$7MBzRjriXr4ThmBO5b01rOlQFYbUFi2u00ZcWn1ntMiN59J.TnJai', 'Bác sĩ Dũng', 'doctor5@medbook.local', '0983456789', 'ACTIVE', NOW(), NOW());

-- User Roles
INSERT INTO user_roles (user_id, role_id, created_at) VALUES
(1, 3, NOW()),
(2, 2, NOW()),
(3, 2, NOW()),
(4, 1, NOW()),
(5, 1, NOW()),
(6, 4, NOW()),
(7, 2, NOW()),
(8, 2, NOW()),
(9, 2, NOW());

-- Doctors (đủ cả 5 chuyên khoa)
INSERT INTO doctors (id, user_id, specialty_id, full_name, phone, license_number, bio, is_active, created_at, updated_at) VALUES
(1, 2, 1, 'Bác sĩ Lan', '0912345678', 'CCHN-0001', 'Bác sĩ chuyên khoa Nội tổng quát', TRUE, NOW(), NOW()),
(2, 3, 2, 'Bác sĩ Huy', '0923456789', 'CCHN-0002', 'Bác sĩ chuyên khoa Nhi khoa', TRUE, NOW(), NOW()),
(3, 7, 3, 'Bác sĩ Thảo', '0961234567', 'CCHN-0003', 'Bác sĩ chuyên khoa Da liễu', TRUE, NOW(), NOW()),
(4, 8, 4, 'Bác sĩ Minh', '0972345678', 'CCHN-0004', 'Bác sĩ chuyên khoa Tim mạch', TRUE, NOW(), NOW()),
(5, 9, 5, 'Bác sĩ Dũng', '0983456789', 'CCHN-0005', 'Bác sĩ chuyên khoa Tai mũi họng', TRUE, NOW(), NOW());

-- Patients
INSERT INTO patients (id, user_id, patient_code, full_name, date_of_birth, gender_code, phone, email, address, emergency_contact_name, emergency_contact_phone, blood_type, allergies, status, created_at, updated_at) VALUES
(1, 4, 'BN000001', 'Nguyễn Minh An', '1990-01-01', 'MALE', '0934567890', 'patient1@medbook.local', 'Hà Nội', 'Người thân 1', '0956789012', 'O', 'Không', 'ACTIVE', NOW(), NOW()),
(2, 5, 'BN000002', 'Trần Gia Bình', '1985-05-15', 'MALE', '0945678901', 'patient2@medbook.local', 'Hà Nội', 'Người thân 2', '0967890123', 'A', 'Phấn hoa', 'ACTIVE', NOW(), NOW());

-- Phần giới thiệu bác sĩ hiện trên trang công khai (V5); dữ liệu hư cấu
UPDATE doctors SET academic_title = 'Thạc sĩ, Bác sĩ chuyên khoa I', years_of_experience = 12,
  education = 'Bác sĩ đa khoa (dữ liệu mẫu); Thạc sĩ Nội khoa (dữ liệu mẫu)',
  expertise = 'Khám và theo dõi tăng huyết áp, đái tháo đường, rối loạn mỡ máu; tư vấn khám sức khỏe định kỳ',
  work_history = 'Bác sĩ khoa Nội (dữ liệu mẫu); bác sĩ Phòng khám MedBook từ năm 2020'
WHERE id = 1;
UPDATE doctors SET academic_title = 'Bác sĩ chuyên khoa I', years_of_experience = 8,
  education = 'Bác sĩ đa khoa (dữ liệu mẫu); Chuyên khoa I Nhi (dữ liệu mẫu)',
  expertise = 'Khám bệnh hô hấp, tiêu hóa thường gặp ở trẻ em; tư vấn dinh dưỡng và lịch tiêm chủng',
  work_history = 'Bác sĩ khoa Nhi (dữ liệu mẫu); bác sĩ Phòng khám MedBook từ năm 2022'
WHERE id = 2;
UPDATE doctors SET academic_title = 'Bác sĩ chuyên khoa I', years_of_experience = 7,
  education = 'Bác sĩ đa khoa (dữ liệu mẫu); Chuyên khoa I Da liễu (dữ liệu mẫu)',
  expertise = 'Điều trị mụn, viêm da cơ địa, dị ứng da và tư vấn chăm sóc da liễu chuyên sâu',
  work_history = 'Bác sĩ khoa Da liễu (dữ liệu mẫu); bác sĩ Phòng khám MedBook từ năm 2021'
WHERE id = 3;
UPDATE doctors SET academic_title = 'Tiến sĩ, Bác sĩ chuyên khoa II', years_of_experience = 15,
  education = 'Bác sĩ đa khoa (dữ liệu mẫu); Tiến sĩ Tim mạch (dữ liệu mẫu)',
  expertise = 'Chẩn đoán và điều trị tăng huyết áp, rối loạn nhịp tim, suy tim và tư vấn phòng ngừa bệnh tim mạch',
  work_history = 'Bác sĩ khoa Tim mạch (dữ liệu mẫu); bác sĩ Phòng khám MedBook từ năm 2019'
WHERE id = 4;
UPDATE doctors SET academic_title = 'Thạc sĩ, Bác sĩ chuyên khoa I', years_of_experience = 10,
  education = 'Bác sĩ đa khoa (dữ liệu mẫu); Thạc sĩ Tai mũi họng (dữ liệu mẫu)',
  expertise = 'Khám và điều trị viêm xoang, viêm mũi dị ứng, viêm amidan và các bệnh lý tai mũi họng',
  work_history = 'Bác sĩ khoa Tai mũi họng (dữ liệu mẫu); bác sĩ Phòng khám MedBook từ năm 2021'
WHERE id = 5;

-- Thông tin sức khỏe bệnh nhân tự khai (V5); dữ liệu hư cấu
UPDATE patients SET height_cm = 170, weight_kg = 65.0, health_insurance_number = 'DN4010000000001',
  chronic_conditions = 'Không', family_history = 'Không ghi nhận' WHERE id = 1;
UPDATE patients SET height_cm = 165, weight_kg = 58.5, health_insurance_number = 'DN4010000000002',
  chronic_conditions = 'Viêm mũi dị ứng (dữ liệu mẫu)', family_history = 'Bố tăng huyết áp (dữ liệu mẫu)' WHERE id = 2;

-- Medical Services
INSERT INTO services (id, code, name, description, duration_minutes, price, status, created_at, updated_at) VALUES
(1, 'DV01', 'Khám tổng quát', 'Khám sức khỏe tổng quát', 30, 200000.00, 'ACTIVE', NOW(), NOW()),
(2, 'DV02', 'Khám chuyên khoa', 'Khám chuyên khoa sâu', 45, 300000.00, 'ACTIVE', NOW(), NOW()),
(3, 'DV03', 'Xét nghiệm máu', 'Xét nghiệm máu cơ bản', 15, 150000.00, 'ACTIVE', NOW(), NOW()),
(4, 'DV04', 'Siêu âm', 'Siêu âm ổ bụng', 20, 250000.00, 'ACTIVE', NOW(), NOW());

-- Medicines
INSERT INTO medicines (id, code, name, unit, description, status, created_at, updated_at) VALUES
(1, 'T01', 'Paracetamol 500mg', 'Viên', 'Giảm đau, hạ sốt', 'ACTIVE', NOW(), NOW()),
(2, 'T02', 'Amoxicillin 500mg', 'Viên', 'Kháng sinh', 'ACTIVE', NOW(), NOW()),
(3, 'T03', 'Vitamin C 500mg', 'Viên', 'Tăng sức đề kháng', 'ACTIVE', NOW(), NOW()),
(4, 'T04', 'Loratadine 10mg', 'Viên', 'Thuốc chống dị ứng', 'ACTIVE', NOW(), NOW()),
(5, 'T05', 'Omeprazole 20mg', 'Viên', 'Giảm tiết axit dạ dày', 'ACTIVE', NOW(), NOW());

-- Appointment Slots (hôm nay cho cả 5 bác sĩ)
INSERT INTO appointment_slots (id, doctor_id, slot_date, start_time, end_time, is_available, status, version, created_at, updated_at) VALUES
(1, 1, CURDATE(), '08:00:00', '08:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(2, 1, CURDATE(), '08:30:00', '09:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(3, 1, CURDATE(), '09:00:00', '09:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(4, 1, CURDATE(), '09:30:00', '10:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(5, 1, CURDATE(), '10:00:00', '10:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(6, 1, CURDATE(), '14:00:00', '14:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(7, 1, CURDATE(), '14:30:00', '15:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(8, 1, CURDATE(), '15:00:00', '15:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(9, 2, CURDATE(), '08:00:00', '08:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(10, 2, CURDATE(), '08:30:00', '09:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(11, 2, CURDATE(), '09:00:00', '09:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(12, 2, CURDATE(), '14:00:00', '14:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(13, 2, CURDATE(), '14:30:00', '15:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
-- Hai khung giờ 45 phút của bác sĩ 2: dịch vụ mẫu dài nhất (DV02, 45 phút) chỉ đặt được vào khung giờ đủ dài
(14, 2, CURDATE(), '15:00:00', '15:45:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(15, 2, CURDATE(), '15:45:00', '16:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
-- Slot mẫu cho Bác sĩ Thảo (3 - Da liễu)
(16, 3, CURDATE(), '08:30:00', '09:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(17, 3, CURDATE(), '09:00:00', '09:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(18, 3, CURDATE(), '14:00:00', '14:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(19, 3, CURDATE(), '14:30:00', '15:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
-- Slot mẫu cho Bác sĩ Minh (4 - Tim mạch)
(20, 4, CURDATE(), '08:00:00', '08:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(21, 4, CURDATE(), '08:30:00', '09:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(22, 4, CURDATE(), '14:00:00', '14:45:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(23, 4, CURDATE(), '15:00:00', '15:45:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
-- Slot mẫu cho Bác sĩ Dũng (5 - Tai mũi họng)
(24, 5, CURDATE(), '09:00:00', '09:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(25, 5, CURDATE(), '09:30:00', '10:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(26, 5, CURDATE(), '14:00:00', '14:30:00', TRUE, 'AVAILABLE', 0, NOW(), NOW()),
(27, 5, CURDATE(), '14:30:00', '15:00:00', TRUE, 'AVAILABLE', 0, NOW(), NOW());

-- Lịch khám đã hoàn thành (quá khứ) để gắn đánh giá mẫu hiển thị trên /reviews và /about
INSERT INTO appointment_slots (id, doctor_id, slot_date, start_time, end_time, is_available, status, version, created_at, updated_at) VALUES
(28, 1, DATEADD('DAY', -3, CURDATE()), '09:00:00', '09:30:00', FALSE, 'BOOKED', 0, NOW(), NOW()),
(29, 2, DATEADD('DAY', -2, CURDATE()), '14:00:00', '14:30:00', FALSE, 'BOOKED', 0, NOW(), NOW()),
(30, 4, DATEADD('DAY', -1, CURDATE()), '08:30:00', '09:00:00', FALSE, 'BOOKED', 0, NOW(), NOW());

INSERT INTO appointments (id, patient_id, doctor_id, slot_id, service_id, status, notes, created_at, updated_at) VALUES
(1, 1, 1, 28, 1, 'COMPLETED', 'Khám sức khỏe định kỳ', DATEADD('DAY', -3, NOW()), DATEADD('DAY', -3, NOW())),
(2, 2, 2, 29, 2, 'COMPLETED', 'Khám hô hấp cho bé', DATEADD('DAY', -2, NOW()), DATEADD('DAY', -2, NOW())),
(3, 1, 4, 30, 2, 'COMPLETED', 'Tư vấn huyết áp', DATEADD('DAY', -1, NOW()), DATEADD('DAY', -1, NOW()));

INSERT INTO doctor_reviews (id, appointment_id, doctor_id, patient_id, rating, comment, status, version, created_at, updated_at) VALUES
(1, 1, 1, 1, 5, 'Bác sĩ Lan khám rất kỹ, tư vấn nhẹ nhàng và giải thích rõ ràng về chỉ số sức khỏe.', 'VISIBLE', 0, DATEADD('DAY', -3, NOW()), DATEADD('DAY', -3, NOW())),
(2, 2, 2, 2, 5, 'Bác sĩ Huy thân thiện với trẻ nhỏ, hướng dẫn chăm sóc và đơn thuốc rất chi tiết.', 'VISIBLE', 0, DATEADD('DAY', -2, NOW()), DATEADD('DAY', -2, NOW())),
(3, 3, 4, 1, 4, 'Bác sĩ Minh chuyên môn vững, quy trình tiếp đón và đặt lịch nhanh gọn.', 'VISIBLE', 0, DATEADD('DAY', -1, NOW()), DATEADD('DAY', -1, NOW()));

-- Bộ đếm IDENTITY của H2 không tự tăng khi chèn ID cố định ở trên, nên INSERT tiếp theo
-- (đăng ký, đặt lịch, ...) sẽ đụng khóa chính. Đặt lại bộ đếm sau phần seed.
ALTER TABLE roles ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE users ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE specialties ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE doctors ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE patients ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE services ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE medicines ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE appointment_slots ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE appointments ALTER COLUMN id RESTART WITH 1000;
ALTER TABLE doctor_reviews ALTER COLUMN id RESTART WITH 1000;

-- Ca làm việc mẫu khớp với slot seed (hôm nay) và 3 ngày kế tiếp cho cả 5 bác sĩ
INSERT INTO doctor_schedules (doctor_id, work_date, start_time, end_time, slot_minutes, created_at, updated_at)
SELECT s.doctor_id, DATEADD('DAY', d.n, CURDATE()), s.start_time, s.end_time, s.slot_minutes, NOW(), NOW()
FROM (SELECT 1 AS doctor_id, TIME '08:00:00' AS start_time, TIME '10:30:00' AS end_time, 30 AS slot_minutes
      UNION ALL SELECT 1, TIME '14:00:00', TIME '15:30:00', 30
      UNION ALL SELECT 2, TIME '08:00:00', TIME '09:30:00', 30
      UNION ALL SELECT 2, TIME '14:00:00', TIME '15:00:00', 30
      UNION ALL SELECT 2, TIME '15:00:00', TIME '16:30:00', 45
      UNION ALL SELECT 3, TIME '08:30:00', TIME '09:30:00', 30
      UNION ALL SELECT 3, TIME '14:00:00', TIME '15:00:00', 30
      UNION ALL SELECT 4, TIME '08:00:00', TIME '09:00:00', 30
      UNION ALL SELECT 4, TIME '14:00:00', TIME '15:45:00', 45
      UNION ALL SELECT 5, TIME '09:00:00', TIME '10:00:00', 30
      UNION ALL SELECT 5, TIME '14:00:00', TIME '15:00:00', 30) s
CROSS JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3) d;

INSERT INTO appointment_slots (doctor_id, slot_date, start_time, end_time, is_available, status, version, created_at, updated_at)
SELECT s.doctor_id, DATEADD('DAY', d.n, s.slot_date), s.start_time, s.end_time, TRUE, 'AVAILABLE', 0, NOW(), NOW()
FROM appointment_slots s
CROSS JOIN (SELECT 1 AS n UNION ALL SELECT 2 UNION ALL SELECT 3) d
WHERE s.id BETWEEN 1 AND 27;
