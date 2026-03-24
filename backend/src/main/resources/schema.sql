-- MySQL数据库初始化脚本 - 支持中文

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
    last_login_time TIMESTAMP,
    last_login_ip VARCHAR(50),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE UNIQUE INDEX IF NOT EXISTS uk_username ON users(username);
CREATE UNIQUE INDEX IF NOT EXISTS uk_email ON users(email);
CREATE UNIQUE INDEX IF NOT EXISTS uk_phone ON users(phone);

-- 信息源表
CREATE TABLE IF NOT EXISTS info_source (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    url VARCHAR(500) NOT NULL,
    icon VARCHAR(500),
    description VARCHAR(500),
    category VARCHAR(50) NOT NULL,
    crawl_frequency INT DEFAULT 3600,
    last_crawl_time TIMESTAMP,
    status TINYINT DEFAULT 1,
    title_selector VARCHAR(500),
    content_selector VARCHAR(500),
    time_selector VARCHAR(500),
    link_selector VARCHAR(500),
    list_selector VARCHAR(500),
    pagination_selector VARCHAR(500),
    selector_type VARCHAR(10) DEFAULT 'css',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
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
    publish_time TIMESTAMP,
    deadline TIMESTAMP,
    tags VARCHAR(1000),
    view_count INT DEFAULT 0,
    favorite_count INT DEFAULT 0,
    is_top TINYINT DEFAULT 0,
    status TINYINT DEFAULT 1,
    crawl_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE UNIQUE INDEX IF NOT EXISTS uk_url_hash ON info(url_hash);

-- 用户收藏表
CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    info_id BIGINT NOT NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE UNIQUE INDEX IF NOT EXISTS uk_user_info ON user_favorite(user_id, info_id);

-- 提醒表
CREATE TABLE IF NOT EXISTS reminder (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    info_id BIGINT NOT NULL,
    remind_time TIMESTAMP NOT NULL,
    advance_days INT DEFAULT 1,
    remind_type VARCHAR(50) DEFAULT 'site',
    status TINYINT DEFAULT 0,
    sent_time TIMESTAMP,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 爬虫日志表
CREATE TABLE IF NOT EXISTS crawl_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_id BIGINT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    total_count INT DEFAULT 0,
    success_count INT DEFAULT 0,
    fail_count INT DEFAULT 0,
    status TINYINT DEFAULT 0,
    error_message TEXT,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 初始化管理员账号
INSERT INTO users (username, password, nickname, email, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'admin@example.com', 1, 1),
('student1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '学生1', 'student1@example.com', 0, 1),
('student2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '学生2', 'student2@example.com', 0, 1);

-- 初始化示例信息源
INSERT INTO info_source (name, url, icon, description, category, crawl_frequency, status) VALUES
('赛氪网', 'https://www.saikr.com/', '/icons/saikr.png', '全国大学生竞赛信息平台', 'competition', 3600, 1),
('我爱竞赛网', 'http://www.52jingsai.com/', '/icons/52jingsai.png', '竞赛信息聚合平台', 'competition', 3600, 1),
('牛客网招聘', 'https://www.nowcoder.com/jobs', '/icons/nowcoder.png', '互联网招聘与实习信息', 'recruitment', 7200, 1);

-- 初始化示例信息
INSERT INTO info (source_id, title, content, url, url_hash, publish_time, deadline, tags, view_count, favorite_count) VALUES
(1, '2026年全国大学生数学建模竞赛', '2026年全国大学生数学建模竞赛即将开始报名...', 'https://www.saikr.com/math/2026', 'hash1', '2026-03-01 10:00:00', '2026-09-15 23:59:59', '["竞赛", "国家级", "数学"]', 150, 25),
(1, '2026年全国大学生电子设计竞赛', '电子设计竞赛是电子信息类专业的传统赛事...', 'https://www.saikr.com/electronic/2026', 'hash2', '2026-03-05 14:30:00', '2026-08-31 23:59:59', '["竞赛", "国家级", "电子"]', 120, 18),
(2, '2026年"挑战杯"全国大学生课外学术科技作品竞赛', '挑战杯竞赛是大学生科技创新创业的重要平台...', 'https://www.52jingsai.com/challenge/2026', 'hash3', '2026-03-10 09:00:00', '2026-10-31 23:59:59', '["竞赛", "国家级", "科技"]', 200, 35),
(3, '腾讯2026校园招聘', '腾讯2026届校园招聘正式启动，招聘软件开发工程师...', 'https://www.nowcoder.com/jobs/tencent/2026', 'hash4', '2026-03-15 10:00:00', '2026-05-31 23:59:59', '["招聘", "互联网", "实习"]', 300, 50),
(3, '阿里巴巴2026实习生招聘', '阿里巴巴集团2026年实习生招聘计划...', 'https://www.nowcoder.com/jobs/alibaba/2026', 'hash5', '2026-03-12 14:00:00', '2026-04-30 23:59:59', '["招聘", "互联网", "实习"]', 280, 42);

-- 初始化示例提醒
INSERT INTO reminder (user_id, info_id, remind_time, advance_days, remind_type, status) VALUES
(2, 1, '2026-09-10 09:00:00', 5, 'site', 0),
(2, 4, '2026-05-25 09:00:00', 6, 'site', 0),
(3, 2, '2026-08-25 09:00:00', 6, 'site', 0);
