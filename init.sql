-- 创建数据库
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET collation_connection = 'utf8mb4_unicode_ci';
SET character_set_server = 'utf8mb4';
CREATE DATABASE IF NOT EXISTS university_score DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE university_score;

-- 1. 角色表
CREATE TABLE IF NOT EXISTS role (
                                    id bigint NOT NULL AUTO_INCREMENT,
                                    role_name varchar(50) NOT NULL,
                                    description varchar(100) DEFAULT NULL,
                                    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    PRIMARY KEY (id),
                                    UNIQUE KEY uk_role_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. 专业表
CREATE TABLE IF NOT EXISTS major (
                                     id bigint NOT NULL AUTO_INCREMENT,
                                     major_name varchar(100) NOT NULL,
                                     major_code varchar(20) DEFAULT NULL,
                                     PRIMARY KEY (id),
                                     UNIQUE KEY uk_major_name (major_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 3. 班级表
CREATE TABLE IF NOT EXISTS class (
                                     id bigint NOT NULL AUTO_INCREMENT,
                                     class_name varchar(100) NOT NULL,
                                     major_id bigint NOT NULL,
                                     PRIMARY KEY (id),
                                     UNIQUE KEY uk_class_name (class_name),
                                     CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 4. 用户表
CREATE TABLE IF NOT EXISTS user (
                                    id bigint NOT NULL AUTO_INCREMENT,
                                    username varchar(50) NOT NULL,
                                    password varchar(255) NOT NULL,
                                    real_name varchar(50) NOT NULL,
                                    gender tinyint DEFAULT 0,
                                    email varchar(100) DEFAULT NULL,
                                    phone varchar(20) DEFAULT NULL,
                                    role_id bigint NOT NULL,
                                    class_id bigint DEFAULT NULL,
                                    status tinyint NOT NULL DEFAULT 1,
                                    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    PRIMARY KEY (id),
                                    UNIQUE KEY uk_username (username),
                                    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES role (id),
                                    CONSTRAINT fk_user_class FOREIGN KEY (class_id) REFERENCES class (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 5. 课程表 (新增字段: course_type, usual_ratio, exam_ratio)
CREATE TABLE IF NOT EXISTS course (
                                      id bigint NOT NULL AUTO_INCREMENT,
                                      course_name varchar(100) NOT NULL,
                                      course_code varchar(20) DEFAULT NULL,
                                      credit decimal(3,1) NOT NULL DEFAULT 0.0,
                                      teacher_id bigint NOT NULL,
                                      semester varchar(20) DEFAULT NULL,
                                      class_hour int DEFAULT 0,
                                      course_type varchar(20) NOT NULL DEFAULT 'REQUIRED' COMMENT '课程类型: REQUIRED必修考试, ELECTIVE选修考查',
                                      usual_ratio decimal(3,2) NOT NULL DEFAULT 0.3 COMMENT '平时成绩占比',
                                      exam_ratio decimal(3,2) NOT NULL DEFAULT 0.7 COMMENT '考试成绩占比',
                                      PRIMARY KEY (id),
                                      UNIQUE KEY uk_course_code (course_code),
                                      CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 6. 成绩表 (不变，但注意 final_score 和 grade_point 由系统计算)
CREATE TABLE IF NOT EXISTS score (
                                     id bigint NOT NULL AUTO_INCREMENT,
                                     student_id bigint NOT NULL,
                                     course_id bigint NOT NULL,
                                     usual_score decimal(5,2) DEFAULT NULL,
                                     exam_score decimal(5,2) DEFAULT NULL,
                                     final_score decimal(5,2) DEFAULT NULL,
                                     grade_point decimal(3,1) DEFAULT NULL,
                                     semester varchar(20) DEFAULT NULL,
                                     create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     PRIMARY KEY (id),
                                     UNIQUE KEY uk_student_course (student_id, course_id),
                                     CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES user (id),
                                     CONSTRAINT fk_score_course FOREIGN KEY (course_id) REFERENCES course (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ========== 插入测试数据 ==========
-- 角色
INSERT INTO role (role_name, description) VALUES
                                              ('ROLE_ADMIN', '系统管理员'),
                                              ('ROLE_TEACHER', '教师'),
                                              ('ROLE_STUDENT', '学生');

-- 专业
INSERT INTO major (major_name, major_code) VALUES
                                               ('计算机科学与技术', 'CS'),
                                               ('软件工程', 'SE'),
                                               ('数据科学与大数据技术', 'DS');

-- 班级
INSERT INTO class (class_name, major_id) VALUES
                                             ('计科2101', 1),
                                             ('计科2102', 1),
                                             ('计科2201', 1),
                                             ('软工2101', 2),
                                             ('软工2201', 2),
                                             ('大数据2101', 3);

-- 用户
INSERT INTO user (username, password, real_name, gender, email, phone, role_id, class_id, status) VALUES
                                                                                                      ('admin', 'temp', '系统管理员', 0, 'admin@univ.edu', NULL, 1, NULL, 1),
                                                                                                      ('t001', 'temp', '张教授', 1, 't001@univ.edu', NULL, 2, NULL, 1),
                                                                                                      ('t002', 'temp', '李讲师', 2, 't002@univ.edu', NULL, 2, NULL, 1),
                                                                                                      ('t003', 'temp', '王副教授', 1, 't003@univ.edu', NULL, 2, NULL, 1),
                                                                                                      ('S210101', 'temp', '张三', 1, 's210101@univ.edu', NULL, 3, 1, 1),
                                                                                                      ('S210102', 'temp', '李四', 2, 's210102@univ.edu', NULL, 3, 1, 1),
                                                                                                      ('S210201', 'temp', '王五', 1, 's210201@univ.edu', NULL, 3, 2, 1),
                                                                                                      ('S220101', 'temp', '赵六', 1, 's220101@univ.edu', NULL, 3, 3, 1),
                                                                                                      ('S210401', 'temp', '孙七', 2, 's210401@univ.edu', NULL, 3, 4, 1),
                                                                                                      ('S220501', 'temp', '周八', 1, 's220501@univ.edu', NULL, 3, 5, 1),
                                                                                                      ('S210601', 'temp', '吴九', 1, 's210601@univ.edu', NULL, 3, 6, 1);

-- 课程（新增 course_type, usual_ratio, exam_ratio）
INSERT INTO course (course_name, course_code, credit, teacher_id, semester, class_hour, course_type, usual_ratio, exam_ratio) VALUES
                                                                                                                                  ('高等数学', 'MATH101', 5.0, 2, '2024-2025-1', 64, 'REQUIRED', 0.30, 0.70),
                                                                                                                                  ('大学英语', 'ENG201', 4.0, 3, '2024-2025-1', 64, 'REQUIRED', 0.30, 0.70),
                                                                                                                                  ('Java程序设计', 'CS301', 3.5, 2, '2024-2025-1', 48, 'ELECTIVE', 1.00, 0.00),
                                                                                                                                  ('数据结构', 'CS302', 4.0, 4, '2024-2025-1', 64, 'REQUIRED', 0.30, 0.70),
                                                                                                                                  ('数据库原理', 'CS303', 3.0, 4, '2024-2025-1', 48, 'REQUIRED', 0.30, 0.70),
                                                                                                                                  ('软件工程概论', 'SE101', 3.0, 3, '2024-2025-1', 48, 'ELECTIVE', 1.00, 0.00);

-- 成绩（根据新规则预计算 final_score 和 grade_point）
-- 必修课：总评 = 平时*平时占比 + 考试*考试占比
-- 选修课：总评 = 平时成绩（因为 exam_ratio=0，exam_score 留 NULL 或 0）
-- 绩点映射：90-100→4.0, 85-89→3.7, 80-84→3.3, 75-79→3.0, 70-74→2.7, 65-69→2.3, 60-64→2.0, <60→0
INSERT INTO score (student_id, course_id, usual_score, exam_score, final_score, grade_point, semester) VALUES
-- 张三 (id=5)
(5, 1, 85, 90, 88.5, 3.7, '2024-2025-1'),   -- 必修: 85*0.3+90*0.7 = 25.5+63=88.5
(5, 2, 78, 82, 80.8, 3.3, '2024-2025-1'),   -- 78*0.3+82*0.7 = 23.4+57.4=80.8
(5, 3, 92, NULL, 92.0, 4.0, '2024-2025-1'), -- 选修: 92*1.0 = 92
-- 李四 (id=6)
(6, 1, 80, 78, 78.6, 3.0, '2024-2025-1'),
(6, 4, 88, 90, 89.4, 4.0, '2024-2025-1'),
(6, 5, 85, 80, 81.5, 3.3, '2024-2025-1'),
-- 王五 (id=7)
(7, 2, 85, 80, 81.5, 3.3, '2024-2025-1'),
(7, 3, 70, NULL, 70.0, 2.7, '2024-2025-1'),
-- 赵六 (id=8)
(8, 1, 90, 92, 91.4, 4.0, '2024-2025-1'),
(8, 6, 78, NULL, 78.0, 3.0, '2024-2025-1'),
-- 孙七 (id=9)
(9, 5, 78, 85, 82.9, 3.3, '2024-2025-1'),
(9, 6, 66, NULL, 66.0, 2.3, '2024-2025-1');

-- 更新密码为 BCrypt 密文（你的 $2a$10$R3lD2eEQVKIRbPIpo2xakeykv0sPlu95xaOxQFYv.M01lRlyRpTtW）
UPDATE user SET password = '$2a$10$R3lD2eEQVKIRbPIpo2xakeykv0sPlu95xaOxQFYv.M01lRlyRpTtW';