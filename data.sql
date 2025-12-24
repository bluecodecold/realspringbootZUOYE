-- ==========================================
-- 0. 全局设置：关闭外键检查 (必须！)
-- ==========================================
SET FOREIGN_KEY_CHECKS = 0;

-- ==========================================
-- 1. 强力清理：同时删除单数和复数表名
-- (防止 Hibernate 自动生成的“幽灵表”残留)
-- ==========================================
DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS appointment;   -- 增加这一行：清理可能的单数表
DROP TABLE IF EXISTS work_schedules;
DROP TABLE IF EXISTS work_schedule; -- 增加这一行
DROP TABLE IF EXISTS health_tips;
DROP TABLE IF EXISTS health_tip;    -- 增加这一行
DROP TABLE IF EXISTS hospital_rooms;
DROP TABLE IF EXISTS hospital_room; -- 增加这一行
DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS announcement;  -- 增加这一行
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS user;          -- 增加这一行

-- ==========================================
-- 2. 正式建表 (注意：ID 全部改为 BIGINT)
-- Java 的 Long 类型对应数据库的 BIGINT，
-- 使用 BIGINT 可以避免未来很多类型冲突问题。
-- ==========================================

-- 创建用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY, -- 改为 BIGINT
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'DOCTOR', 'PATIENT', 'NURSE') NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_username (username),
    INDEX idx_role (role)
);

-- 创建公告表
CREATE TABLE announcements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY, -- 改为 BIGINT
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    publisher_id BIGINT NOT NULL,         -- 改为 BIGINT (对应 users.id)
    publish_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (publisher_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_publish_time (publish_time)
);

-- 创建病房表
CREATE TABLE hospital_rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY, -- 改为 BIGINT
    room_number VARCHAR(20) UNIQUE NOT NULL,
    bed_count INT NOT NULL,
    occupied_beds INT DEFAULT 0,
    department VARCHAR(50) NOT NULL,
    description TEXT,
    status ENUM('AVAILABLE', 'OCCUPIED', 'MAINTENANCE', 'FULL') DEFAULT 'AVAILABLE',
    daily_price DECIMAL(10, 2) NOT NULL,
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW(),
    INDEX idx_department (department),
    INDEX idx_status (status)
);

-- 创建健康常识表
CREATE TABLE health_tips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY, -- 改为 BIGINT
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    author_id BIGINT NOT NULL,            -- 改为 BIGINT
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    view_count INT DEFAULT 0,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_category (category),
    INDEX idx_create_time (create_time)
);

-- 创建排班表
CREATE TABLE work_schedules (
id BIGINT AUTO_INCREMENT PRIMARY KEY,
doctor_id BIGINT NOT NULL,
day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY') NOT NULL,
start_time TIME NOT NULL,
end_time TIME NOT NULL,
start_date DATE NOT NULL,

end_date DATE,                 -- 之前补的
leave_reason VARCHAR(255),     -- 👈 这次补上这个！

shift_type VARCHAR(20) NOT NULL,
is_on_leave BOOLEAN DEFAULT FALSE,
create_time DATETIME DEFAULT NOW(),
update_time DATETIME DEFAULT NOW(),

FOREIGN KEY (doctor_id) REFERENCES users(id) ON DELETE CASCADE,
UNIQUE KEY uk_doctor_schedule (doctor_id, day_of_week, start_date)
);

-- 创建预约表
CREATE TABLE appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY, -- 改为 BIGINT
    patient_id BIGINT NOT NULL,           -- 改为 BIGINT
    doctor_id BIGINT NOT NULL,            -- 改为 BIGINT
    appointment_time DATETIME NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    symptoms TEXT,
    diagnosis TEXT,
    prescription TEXT,
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW(),
    FOREIGN KEY (patient_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_appointment_time (appointment_time),
    INDEX idx_status (status)
);

-- ==========================================
-- 3. 插入初始化数据
-- ==========================================

-- 初始化管理员用户
INSERT INTO users (username, password, real_name, phone, email, role, create_time, update_time, is_active) 
VALUES ('admin', 'password', '系统管理员', '13800000000', 'admin@hospital.com', 'ADMIN', NOW(), NOW(), true);

-- 初始化医生用户
INSERT INTO users (username, password, real_name, phone, email, role, create_time, update_time, is_active) 
VALUES ('doctor1', 'password', '张医生', '13800000001', 'zhang@hospital.com', 'DOCTOR', NOW(), NOW(), true);

INSERT INTO users (username, password, real_name, phone, email, role, create_time, update_time, is_active) 
VALUES ('doctor2', 'password', '李医生', '13800000002', 'li@hospital.com', 'DOCTOR', NOW(), NOW(), true);

-- 初始化患者用户
INSERT INTO users (username, password, real_name, phone, email, role, create_time, update_time, is_active) 
VALUES ('patient1', 'password', '王小明', '13800000101', 'wang@example.com', 'PATIENT', NOW(), NOW(), true);

INSERT INTO users (username, password, real_name, phone, email, role, create_time, update_time, is_active) 
VALUES ('patient2', 'password', '刘小红', '13800000102', 'liu@example.com', 'PATIENT', NOW(), NOW(), true);

-- 初始化医院公告
INSERT INTO announcements (title, content, publisher_id, publish_time, update_time, is_active) 
VALUES ('欢迎使用医疗管理系统', '欢迎使用本医疗管理系统，请各用户按照各自权限进行操作。如有问题请联系系统管理员。', 1, NOW(), NOW(), true);

INSERT INTO announcements (title, content, publisher_id, publish_time, update_time, is_active) 
VALUES ('系统使用说明', '本系统提供在线预约挂号、病历管理、药方管理等功能。医生可以管理患者信息和开具药方，患者可以查看个人健康信息。', 1, NOW(), NOW(), true);

-- 初始化病房信息
INSERT INTO hospital_rooms (room_number, bed_count, occupied_beds, department, description, status, daily_price) VALUES ('101', 4, 2, '内科', '内科病房，设施齐全', 'AVAILABLE', 200.0);

INSERT INTO hospital_rooms (room_number, bed_count, occupied_beds, department, description, status, daily_price) VALUES ('102', 4, 1, '外科', '外科病房，术后护理', 'AVAILABLE', 250.0);

INSERT INTO hospital_rooms (room_number, bed_count, occupied_beds, department, description, status, daily_price) VALUES ('201', 2, 2, 'ICU', '重症监护病房，设备先进', 'FULL', 800.0);