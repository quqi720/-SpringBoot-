-- 重新导入测试数据，使用正确的字符集
SET NAMES utf8mb4;

-- 清理现有数据（保留用户数据）
DELETE FROM info;
DELETE FROM info_source;
DELETE FROM reminder;
DELETE FROM user_favorite;

-- 重置自增ID
ALTER TABLE info AUTO_INCREMENT = 1;
ALTER TABLE info_source AUTO_INCREMENT = 1;
ALTER TABLE reminder AUTO_INCREMENT = 1;
ALTER TABLE user_favorite AUTO_INCREMENT = 1;

-- 初始化示例信息源
INSERT INTO info_source (name, url, icon, description, category, crawl_frequency, status) VALUES
('赛氪网', 'https://www.saikr.com/', '/icons/saikr.png', '全国大学生竞赛信息平台', 'competition', 3600, 1),
('我爱竞赛网', 'http://www.52jingsai.com/', '/icons/52jingsai.png', '竞赛信息聚合平台', 'competition', 3600, 1),
('牛客网招聘', 'https://www.nowcoder.com/jobs', '/icons/nowcoder.png', '互联网招聘与实习信息', 'recruitment', 7200, 1);

-- 初始化示例信息
INSERT INTO info (source_id, title, content, url, url_hash, publish_time, deadline, tags, view_count, favorite_count) VALUES
(1, '2026年全国大学生数学建模竞赛', '2026年全国大学生数学建模竞赛即将开始报名，本次竞赛面向全国高校在校本科生，旨在培养学生的创新意识和团队协作精神。竞赛题目涵盖数学建模的各个领域，包括优化问题、数据分析、预测模型等。参赛队伍需在规定时间内完成建模、求解和论文撰写。', 'https://www.saikr.com/math/2026', 'hash1', '2026-03-01 10:00:00', '2026-09-15 23:59:59', '["竞赛", "国家级", "数学"]', 150, 25),
(1, '2026年全国大学生电子设计竞赛', '电子设计竞赛是电子信息类专业的传统赛事，旨在培养学生的实践能力和创新精神。竞赛内容包括模拟电路设计、数字电路设计、嵌入式系统开发等。参赛队伍需在规定时间内完成作品设计、制作和测试。', 'https://www.saikr.com/electronic/2026', 'hash2', '2026-03-05 14:30:00', '2026-08-31 23:59:59', '["竞赛", "国家级", "电子"]', 120, 18),
(2, '2026年"挑战杯"全国大学生课外学术科技作品竞赛', '挑战杯竞赛是大学生科技创新创业的重要平台，分为自然科学类学术论文、哲学社会科学类社会调查报告和学术论文、科技发明制作三类。竞赛旨在培养大学生的创新精神和实践能力。', 'https://www.52jingsai.com/challenge/2026', 'hash3', '2026-03-10 09:00:00', '2026-10-31 23:59:59', '["竞赛", "国家级", "科技"]', 200, 35),
(3, '腾讯2026校园招聘', '腾讯2026届校园招聘正式启动，招聘软件开发工程师、产品经理、数据分析师等多个岗位。腾讯为应届生提供完善的培训体系和职业发展通道，欢迎有志于互联网行业的同学加入。', 'https://www.nowcoder.com/jobs/tencent/2026', 'hash4', '2026-03-15 10:00:00', '2026-05-31 23:59:59', '["招聘", "互联网", "实习"]', 300, 50),
(3, '阿里巴巴2026实习生招聘', '阿里巴巴集团2026年实习生招聘计划，面向2027届毕业生。实习岗位包括技术研发、产品运营、市场营销等。实习生将有机会参与实际项目，获得导师指导，表现优秀者有机会获得正式录用。', 'https://www.nowcoder.com/jobs/alibaba/2026', 'hash5', '2026-03-12 14:00:00', '2026-04-30 23:59:59', '["招聘", "互联网", "实习"]', 280, 42);

-- 初始化示例提醒
INSERT INTO reminder (user_id, info_id, remind_time, advance_days, remind_type, status) VALUES
(2, 1, '2026-09-10 09:00:00', 5, 'site', 0),
(2, 4, '2026-05-25 09:00:00', 6, 'site', 0),
(3, 2, '2026-08-25 09:00:00', 6, 'site', 0);

-- 验证数据导入
SELECT '信息源数量:' AS label, COUNT(*) AS count FROM info_source
UNION ALL
SELECT '信息数量:', COUNT(*) FROM info
UNION ALL
SELECT '提醒数量:', COUNT(*) FROM reminder;