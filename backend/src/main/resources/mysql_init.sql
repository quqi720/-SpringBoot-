-- MySQL数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS info_aggregation CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE info_aggregation;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(500),
    role TINYINT DEFAULT 0,
    status TINYINT DEFAULT 1,
    wechat_openid VARCHAR(100),
    wechat_unionid VARCHAR(100),
    last_login_time TIMESTAMP NULL,
    last_login_ip VARCHAR(50),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 信息源表
CREATE TABLE IF NOT EXISTS info_source (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    url VARCHAR(500) NOT NULL,
    icon VARCHAR(500),
    description VARCHAR(500),
    category VARCHAR(50) NOT NULL,
    crawl_frequency INT DEFAULT 3600,
    last_crawl_time TIMESTAMP NULL,
    status TINYINT DEFAULT 1,
    title_selector VARCHAR(500),
    content_selector VARCHAR(500),
    time_selector VARCHAR(500),
    link_selector VARCHAR(500),
    list_selector VARCHAR(500),
    pagination_selector VARCHAR(500),
    selector_type VARCHAR(10) DEFAULT 'css',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 信息表
CREATE TABLE IF NOT EXISTS info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_id BIGINT NOT NULL,
    title VARCHAR(500) NOT NULL,
    content LONGTEXT,
    summary VARCHAR(500),
    url VARCHAR(1000) NOT NULL,
    url_hash VARCHAR(64) NOT NULL,
    publish_time TIMESTAMP NULL,
    deadline TIMESTAMP NULL,
    tags VARCHAR(1000),
    view_count INT DEFAULT 0,
    favorite_count INT DEFAULT 0,
    is_top TINYINT DEFAULT 0,
    status TINYINT DEFAULT 1,
    crawl_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_url_hash (url_hash),
    KEY idx_source_id (source_id),
    KEY idx_deadline (deadline),
    KEY idx_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 提醒表
CREATE TABLE IF NOT EXISTS reminder (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    info_id BIGINT NOT NULL,
    remind_time TIMESTAMP NOT NULL,
    advance_days INT DEFAULT 1,
    remind_type VARCHAR(50) DEFAULT 'site',
    status TINYINT DEFAULT 0,
    sent_time TIMESTAMP NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_user_id (user_id),
    KEY idx_info_id (info_id),
    KEY idx_remind_time (remind_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户收藏表
CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    info_id BIGINT NOT NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_user_info (user_id, info_id),
    KEY idx_user_id (user_id),
    KEY idx_info_id (info_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户订阅表
CREATE TABLE IF NOT EXISTS user_subscription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    source_id BIGINT NOT NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_user_source (user_id, source_id),
    KEY idx_user_id (user_id),
    KEY idx_source_id (source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 标签表
CREATE TABLE IF NOT EXISTS tag (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    color VARCHAR(20),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 爬虫日志表
CREATE TABLE IF NOT EXISTS crawl_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_id BIGINT NOT NULL,
    status TINYINT DEFAULT 1,
    message TEXT,
    crawl_count INT DEFAULT 0,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_source_id (source_id),
    KEY idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 通知表
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    type VARCHAR(50) DEFAULT 'system',
    status TINYINT DEFAULT 0,
    read_time TIMESTAMP NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    KEY idx_user_id (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 初始化管理员账号
-- 密码都是: admin123 (BCrypt加密)
INSERT INTO users (username, password, nickname, email, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'admin@example.com', 1, 1),
('student1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '学生1', 'student1@example.com', 0, 1),
('student2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '学生2', 'student2@example.com', 0, 1);

-- 初始化示例信息源
INSERT INTO info_source (name, url, icon, description, category, crawl_frequency, status) VALUES
('赛氪网', 'https://www.saikr.com/', '/icons/saikr.png', '全国大学生竞赛信息平台', 'competition', 3600, 1),
('我爱竞赛网', 'http://www.52jingsai.com/', '/icons/52jingsai.png', '竞赛信息聚合平台', 'competition', 3600, 1),
('牛客网招聘', 'https://www.nowcoder.com/jobs', '/icons/nowcoder.png', '互联网招聘与实习信息', 'recruitment', 7200, 1),
('BOSS直聘', 'https://www.zhipin.com/', '/icons/zhipin.png', '互联网招聘平台', 'recruitment', 7200, 1),
('学校官网通知', 'https://www.university.edu/notice', '/icons/university.png', '学校官方通知公告', 'notice', 1800, 1);

-- 初始化示例信息
INSERT INTO info (source_id, title, content, url, url_hash, publish_time, deadline, tags, view_count, favorite_count) VALUES
(1, '2026年全国大学生数学建模竞赛', '2026年全国大学生数学建模竞赛即将开始报名，本次竞赛面向全国在校大学生，旨在培养学生的创新意识和团队协作精神。', 'https://www.saikr.com/math/2026', 'hash_math_2026', '2026-03-01 10:00:00', '2026-09-15 23:59:59', '["竞赛", "国家级", "数学", "建模"]', 150, 25),
(1, '2026年全国大学生电子设计竞赛', '电子设计竞赛是电子信息类专业的传统赛事，涵盖电路设计、嵌入式系统、信号处理等多个方向。', 'https://www.saikr.com/electronic/2026', 'hash_electronic_2026', '2026-03-05 14:30:00', '2026-08-31 23:59:59', '["竞赛", "国家级", "电子", "设计"]', 120, 18),
(2, '2026年"挑战杯"全国大学生课外学术科技作品竞赛', '挑战杯竞赛是大学生科技创新创业的重要平台，分为自然科学类、哲学社会科学类和科技发明制作类。', 'https://www.52jingsai.com/challenge/2026', 'hash_challenge_2026', '2026-03-10 09:00:00', '2026-10-31 23:59:59', '["竞赛", "国家级", "科技", "创新"]', 200, 35),
(3, '腾讯2026校园招聘', '腾讯2026届校园招聘正式启动，招聘软件开发工程师、产品经理、数据分析师等多个岗位。', 'https://www.nowcoder.com/jobs/tencent/2026', 'hash_tencent_2026', '2026-03-15 10:00:00', '2026-05-31 23:59:59', '["招聘", "互联网", "实习", "腾讯"]', 300, 50),
(3, '阿里巴巴2026实习生招聘', '阿里巴巴集团2026年实习生招聘计划，提供技术、产品、运营、设计等多个方向的实习机会。', 'https://www.nowcoder.com/jobs/alibaba/2026', 'hash_alibaba_2026', '2026-03-12 14:00:00', '2026-04-30 23:59:59', '["招聘", "互联网", "实习", "阿里巴巴"]', 280, 42),
(4, '字节跳动2026春招', '字节跳动2026春季招聘火热进行中，招聘后端开发、前端开发、算法工程师等岗位。', 'https://www.zhipin.com/job_detail/bytedance_2026', 'hash_bytedance_2026', '2026-03-18 09:00:00', '2026-04-15 23:59:59', '["招聘", "互联网", "春招", "字节跳动"]', 320, 55),
(5, '关于2026年春季学期教学安排的通知', '根据学校教学工作安排，现将2026年春季学期教学相关事宜通知如下。', 'https://www.university.edu/notice/2026_spring', 'hash_notice_spring_2026', '2026-03-01 08:00:00', '2026-03-31 23:59:59', '["通知", "教学", "学期安排"]', 450, 30),
(5, '2026届毕业生就业指导讲座安排', '为帮助2026届毕业生更好地就业，就业指导中心将举办系列就业指导讲座。', 'https://www.university.edu/notice/employment_2026', 'hash_employment_2026', '2026-03-05 14:00:00', '2026-03-25 23:59:59', '["通知", "就业", "毕业生", "讲座"]', 380, 28);

-- 初始化示例提醒
INSERT INTO reminder (user_id, info_id, remind_time, advance_days, remind_type, status) VALUES
(2, 1, '2026-09-10 09:00:00', 5, 'site', 0),
(2, 4, '2026-05-25 09:00:00', 6, 'site', 0),
(3, 2, '2026-08-25 09:00:00', 6, 'site', 0),
(2, 6, '2026-04-10 09:00:00', 5, 'site', 0),
(3, 5, '2026-04-25 09:00:00', 5, 'site', 0);

-- 初始化示例收藏
INSERT INTO user_favorite (user_id, info_id) VALUES
(2, 1),
(2, 4),
(2, 6),
(3, 2),
(3, 5),
(3, 7);

-- 初始化示例订阅
INSERT INTO user_subscription (user_id, source_id) VALUES
(2, 1),
(2, 3),
(3, 2),
(3, 4),
(2, 5);

-- 初始化标签
INSERT INTO tag (name, color) VALUES
('竞赛', '#FF6B6B'),
('招聘', '#4ECDC4'),
('通知', '#45B7D1'),
('国家级', '#96CEB4'),
('实习', '#FFEAA7'),
('互联网', '#DDA0DD'),
('数学', '#98D8C8'),
('电子', '#F7DC6F'),
('科技', '#BB8FCE');

-- 初始化爬虫日志
INSERT INTO crawl_log (source_id, status, message, crawl_count, start_time, end_time) VALUES
(1, 1, '爬取成功，获取5条新信息', 5, '2026-03-18 02:00:00', '2026-03-18 02:05:30'),
(2, 1, '爬取成功，获取3条新信息', 3, '2026-03-18 03:00:00', '2026-03-18 03:04:15'),
(3, 1, '爬取成功，获取4条新信息', 4, '2026-03-18 04:00:00', '2026-03-18 04:06:45');

-- 初始化通知
INSERT INTO notification (user_id, title, content, type, status) VALUES
(2, '新的竞赛信息', '2026年全国大学生数学建模竞赛已发布，请及时查看。', 'competition', 0),
(2, '招聘提醒', '腾讯2026校园招聘即将截止，请及时投递简历。', 'recruitment', 0),
(3, '竞赛提醒', '2026年全国大学生电子设计竞赛报名即将开始。', 'competition', 0),
(3, '系统通知', '欢迎使用多源信息智能聚合平台！', 'system', 1);

-- 显示初始化完成信息
SELECT 'Database initialization completed successfully!' AS message;