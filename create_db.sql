-- 创建数据库并指定字符集
CREATE DATABASE IF NOT EXISTS `campus_info` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用该数据库
USE `campus_info`;

-- (可选) 创建用户并授权，如果使用默认root账户则不需要这一步
-- CREATE USER 'campus_user'@'localhost' IDENTIFIED BY 'campus_password';
-- GRANT ALL PRIVILEGES ON campus_info.* TO 'campus_user'@'localhost';
-- FLUSH PRIVILEGES;
