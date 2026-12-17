-- ============================================================
-- 计算机学科在线作业系统：建库建表 + 测试数据
-- MySQL 8.4 / utf8mb4
-- 测试账号密码统一为 123456（BCrypt 加密存储）
--   管理员 admin / 教师 teacher01、teacher02 / 学生 stu001 ~ stu008
-- ============================================================

CREATE DATABASE IF NOT EXISTS assignment_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE assignment_system;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS submission;
DROP TABLE IF EXISTS assignment;
DROP TABLE IF EXISTS course_class;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS major;
SET FOREIGN_KEY_CHECKS = 1;

-- 专业表
CREATE TABLE major (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '专业名称',
    code        VARCHAR(20)  NOT NULL COMMENT '专业代码',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (code)
) ENGINE = InnoDB COMMENT = '专业表';

-- 班级表
CREATE TABLE class_info (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '班级名称',
    major_id    BIGINT       NOT NULL COMMENT '所属专业',
    grade       INT          NOT NULL COMMENT '年级，如 2024',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_class_major (major_id),
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB COMMENT = '班级表';

-- 用户表（管理员/教师/学生统一存放，role 区分）
CREATE TABLE sys_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username      VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
    real_name     VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role          VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    class_id      BIGINT       NULL COMMENT '所属班级（学生必填，教师/管理员为空）',
    phone         VARCHAR(20)  NULL COMMENT '手机号',
    email         VARCHAR(100) NULL COMMENT '邮箱',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_class (class_id),
    KEY idx_user_role (role),
    CONSTRAINT fk_user_class FOREIGN KEY (class_id) REFERENCES class_info (id)
) ENGINE = InnoDB COMMENT = '用户表';

-- 课程表
CREATE TABLE course (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(100) NOT NULL COMMENT '课程名称',
    code        VARCHAR(20)  NOT NULL COMMENT '课程代码',
    teacher_id  BIGINT       NOT NULL COMMENT '授课教师',
    credit      DECIMAL(3,1) NOT NULL DEFAULT 2.0 COMMENT '学分',
    semester    VARCHAR(20)  NOT NULL COMMENT '学期，如 2026-2027-1',
    description VARCHAR(500) NULL COMMENT '课程简介',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (code),
    KEY idx_course_teacher (teacher_id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user (id)
) ENGINE = InnoDB COMMENT = '课程表';

-- 课程-班级关联表（一门课可面向多个班级）
CREATE TABLE course_class (
    id        BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id BIGINT NOT NULL COMMENT '课程',
    class_id  BIGINT NOT NULL COMMENT '班级',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_class (course_id, class_id),
    CONSTRAINT fk_cc_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_cc_class FOREIGN KEY (class_id) REFERENCES class_info (id)
) ENGINE = InnoDB COMMENT = '课程班级关联表';

-- 作业表
CREATE TABLE assignment (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    course_id   BIGINT       NOT NULL COMMENT '所属课程',
    class_id    BIGINT       NOT NULL COMMENT '发布班级',
    title       VARCHAR(100) NOT NULL COMMENT '作业标题',
    content     TEXT         NOT NULL COMMENT '作业要求',
    deadline    DATETIME     NOT NULL COMMENT '截止时间',
    total_score INT          NOT NULL DEFAULT 100 COMMENT '满分',
    status      VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED' COMMENT '状态：DRAFT草稿/PUBLISHED已发布/CLOSED已截止',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_assignment_course (course_id),
    KEY idx_assignment_class (class_id),
    CONSTRAINT fk_assignment_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_assignment_class FOREIGN KEY (class_id) REFERENCES class_info (id)
) ENGINE = InnoDB COMMENT = '作业表';

-- 提交表（同一学生同一作业只保留一条最新记录，version 记录提交次数）
CREATE TABLE submission (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    assignment_id BIGINT     NOT NULL COMMENT '作业',
    student_id  BIGINT       NOT NULL COMMENT '学生',
    content     TEXT         NULL COMMENT '提交内容（文字）',
    file_url    VARCHAR(255) NULL COMMENT '附件链接',
    status      VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态：SUBMITTED已提交/GRADED已批改/RETURNED已退回',
    is_late     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否迟交：1是 0否',
    score       DECIMAL(5,1) NULL COMMENT '得分',
    comment     VARCHAR(500) NULL COMMENT '教师评语',
    version     INT          NOT NULL DEFAULT 1 COMMENT '提交次数',
    submit_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近提交时间',
    grade_time  DATETIME     NULL COMMENT '批改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_submission (assignment_id, student_id),
    KEY idx_submission_student (student_id),
    CONSTRAINT fk_submission_assignment FOREIGN KEY (assignment_id) REFERENCES assignment (id),
    CONSTRAINT fk_submission_student FOREIGN KEY (student_id) REFERENCES sys_user (id)
) ENGINE = InnoDB COMMENT = '作业提交表';

-- 操作日志表（AOP 切面写入，用于展示 AOP 与审计）
CREATE TABLE operation_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NULL COMMENT '操作用户',
    username    VARCHAR(50)  NULL COMMENT '操作账号',
    operation   VARCHAR(100) NOT NULL COMMENT '操作描述',
    method      VARCHAR(200) NULL COMMENT '调用方法',
    params      TEXT         NULL COMMENT '请求参数',
    ip          VARCHAR(50)  NULL COMMENT 'IP地址',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_log_user (user_id),
    KEY idx_log_time (create_time)
) ENGINE = InnoDB COMMENT = '操作日志表';

-- ============================ 测试数据 ============================

INSERT INTO major (id, name, code) VALUES
(1, '软件工程', 'SE'),
(2, '计算机科学与技术', 'CS'),
(3, '数据科学与大数据技术', 'DS');

INSERT INTO class_info (id, name, major_id, grade) VALUES
(1, '24软件开发1班', 1, 2024),
(2, '24软件开发2班', 1, 2024),
(3, '24计算机1班', 2, 2024),
(4, '24大数据1班', 3, 2024);

-- 密码均为 123456 的 BCrypt 哈希
INSERT INTO sys_user (id, username, password_hash, real_name, role, class_id, phone, email) VALUES
(1,  'admin',     '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '系统管理员', 'ADMIN',   NULL, '13800000001', 'admin@jxust.edu.cn'),
(2,  'teacher01', '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '张老师',     'TEACHER', NULL, '13800000002', 'zhang@jxust.edu.cn'),
(3,  'teacher02', '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '李老师',     'TEACHER', NULL, '13800000003', 'li@jxust.edu.cn'),
(4,  'stu001',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '王小明',     'STUDENT', 1, '13900000001', 'stu001@stu.jxust.edu.cn'),
(5,  'stu002',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '刘小红',     'STUDENT', 1, '13900000002', 'stu002@stu.jxust.edu.cn'),
(6,  'stu003',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '陈大伟',     'STUDENT', 1, '13900000003', 'stu003@stu.jxust.edu.cn'),
(7,  'stu004',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '杨小丽',     'STUDENT', 2, '13900000004', 'stu004@stu.jxust.edu.cn'),
(8,  'stu005',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '周小强',     'STUDENT', 2, '13900000005', 'stu005@stu.jxust.edu.cn'),
(9,  'stu006',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '吴小芳',     'STUDENT', 3, '13900000006', 'stu006@stu.jxust.edu.cn'),
(10, 'stu007',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '郑小刚',     'STUDENT', 3, '13900000007', 'stu007@stu.jxust.edu.cn'),
(11, 'stu008',    '$2b$12$r8fHSrBfiuMd6X6mwacExOY8Wjipv/TWNwhKAQQODP9Fa6LKfEeJq', '孙小梅',     'STUDENT', 4, '13900000008', 'stu008@stu.jxust.edu.cn');

INSERT INTO course (id, name, code, teacher_id, credit, semester, description) VALUES
(1, 'JavaWeb应用开发', 'SE301', 2, 3.0, '2026-2027-1', 'Servlet、JSP、Spring、Spring MVC 与 MyBatis'),
(2, '数据库原理',      'CS205', 3, 3.5, '2026-2027-1', '关系模型、SQL、事务与索引'),
(3, '数据结构',        'CS201', 2, 4.0, '2026-2027-1', '线性表、树、图与排序查找');

INSERT INTO course_class (course_id, class_id) VALUES
(1, 1), (1, 2),
(2, 1), (2, 3),
(3, 3), (3, 4);

INSERT INTO assignment (id, course_id, class_id, title, content, deadline, total_score, status) VALUES
(1, 1, 1, 'Servlet 基础练习', '完成一个用户登录 Servlet，要求使用 Session 保存登录状态，并说明转发与重定向的区别。', '2026-12-20 23:59:00', 100, 'PUBLISHED'),
(2, 1, 1, 'Spring MVC 作业', '使用 Spring MVC 实现课程列表查询接口，返回 JSON，并写出请求处理流程。', '2026-12-28 23:59:00', 100, 'PUBLISHED'),
(3, 2, 1, 'SQL 查询练习', '完成 10 道多表连接与分组统计查询，提交 SQL 语句及运行结果截图说明。', '2026-12-18 23:59:00', 100, 'PUBLISHED'),
(4, 3, 3, '二叉树遍历', '实现二叉树的前序、中序、后序遍历，并分析时间复杂度。', '2027-01-02 23:59:00', 100, 'PUBLISHED');

INSERT INTO submission (assignment_id, student_id, content, status, is_late, score, comment, version, submit_time, grade_time) VALUES
(1, 4, '已完成登录 Servlet，使用 HttpSession 保存用户信息，转发与重定向区别见附件说明。', 'GRADED',    0, 92, '完成质量较好，Session 使用正确。', 1, '2026-12-16 20:30:00', '2026-12-17 10:00:00'),
(1, 5, '登录功能已实现，转发与重定向的区别已整理。',                                       'SUBMITTED', 0, NULL, NULL, 1, '2026-12-17 09:15:00', NULL),
(1, 6, '初步完成，未处理 Session 失效情况。',                                               'RETURNED',  0, NULL, '请补充 Session 失效处理后重新提交。', 1, '2026-12-15 22:40:00', '2026-12-16 14:20:00'),
(3, 4, '10 道 SQL 已完成，含多表连接与分组统计。',                                         'GRADED',    0, 88, '第 7 题分组条件可再优化。', 2, '2026-12-17 21:05:00', '2026-12-17 22:00:00'),
(3, 5, 'SQL 练习提交，迟交说明：家中网络故障。',                                           'SUBMITTED', 1, NULL, NULL, 1, '2026-12-19 08:20:00', NULL),
(4, 9, '三种遍历均已实现，复杂度分析见正文。',                                             'SUBMITTED', 0, NULL, NULL, 1, '2026-12-17 16:00:00', NULL);

INSERT INTO operation_log (user_id, username, operation, method, params, ip) VALUES
(2, 'teacher01', '发布作业', 'AssignmentController.create', '{"title":"Servlet 基础练习"}', '127.0.0.1'),
(4, 'stu001',    '提交作业', 'SubmissionController.submit', '{"assignmentId":1}', '127.0.0.1');
