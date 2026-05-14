CREATE DATABASE IF NOT EXISTS campus_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE campus_db;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '学号/工号',
    password VARCHAR(100) NOT NULL COMMENT '加密密码',
    real_name VARCHAR(50) COMMENT '姓名',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) NOT NULL COMMENT '角色: STUDENT, TEACHER, ADMIN',
    avatar VARCHAR(255) COMMENT '头像',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    status TINYINT DEFAULT 1 COMMENT '状态: 1启用, 0禁用'
) COMMENT '系统用户表';

-- 课程资料表
CREATE TABLE IF NOT EXISTS course_material (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '资料标题',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    teacher_id BIGINT NOT NULL COMMENT '上传教师ID',
    semester VARCHAR(50) COMMENT '学期',
    description TEXT COMMENT '简介',
    file_url VARCHAR(255) NOT NULL COMMENT '文件路径',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '课程资料表';

-- 项目表
CREATE TABLE IF NOT EXISTS project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '项目名称',
    description TEXT COMMENT '项目描述',
    course_name VARCHAR(100) COMMENT '所属课程',
    creator_id BIGINT NOT NULL COMMENT '创建者ID',
    invite_code VARCHAR(20) UNIQUE COMMENT '邀请码',
    end_date DATE COMMENT '截止日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '项目表';

-- 项目成员表
CREATE TABLE IF NOT EXISTS project_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(20) DEFAULT 'MEMBER' COMMENT '角色: LEADER, MEMBER',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_project_user (project_id, user_id)
) COMMENT '项目成员表';

-- 项目任务表
CREATE TABLE IF NOT EXISTS project_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    status VARCHAR(20) DEFAULT 'TODO' COMMENT '状态: TODO, DOING, TESTING, DONE',
    assignee_id BIGINT COMMENT '负责人ID',
    due_date DATE COMMENT '截止日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '项目任务表';

-- 社区帖子表
CREATE TABLE IF NOT EXISTS forum_post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    content LONGTEXT NOT NULL,
    author_id BIGINT NOT NULL,
    category VARCHAR(50) COMMENT '板块: QA, JOB, DISCUSS, MARKET',
    view_count INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_top TINYINT DEFAULT 0 COMMENT '置顶',
    is_essence TINYINT DEFAULT 0 COMMENT '加精'
) COMMENT '论坛帖子表';

-- 二手商品表
CREATE TABLE IF NOT EXISTS market_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    original_price DECIMAL(10, 2),
    seller_id BIGINT NOT NULL,
    image_url VARCHAR(255),
    status TINYINT DEFAULT 1 COMMENT '1: On Sale, 0: Sold',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '二手商品表';

-- 初始管理员账号 (admin/123456 - 需加密)
INSERT INTO sys_user (username, password, real_name, role, email) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOcd7.g/e.2na', '系统管理员', 'ADMIN', 'admin@campus.com');
