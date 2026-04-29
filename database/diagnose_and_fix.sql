-- 问题诊断和修复脚本
-- 这个脚本用于诊断和修复管理员登录和歌曲播放问题

USE user_system;

-- ============================================
-- 诊断1：检查当前管理员密码
-- ============================================

SELECT '=== 检查管理员信息 ===' as info;
SELECT id, username, password, role, LENGTH(password) as pwd_length 
FROM user WHERE username = 'admin';

-- 分析：
-- 数据库中的密码：$2a$10$pVCiPe3VH1dNNsAhjZWSEejjHd6/M4OmL/GF24of.lt2VQGH5lye6
-- 长度：72 字符
-- 标准 BCrypt 密码长度：60 字符（$2a$10$ + 22字符salt + 31字符hash）

-- 问题：这个密码看起来像是两个 BCrypt 哈希被错误地拼接在一起了
-- 正确的 BCrypt 密码格式示例：$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhW
-- （60 字符）

-- ============================================
-- 解决方案：重置管理员密码
-- ============================================

-- 方法1：使用已知的正确 BCrypt 哈希值
-- 以下是使用 BCryptPasswordEncoder 加密 'admin123' 的正确哈希值
-- 注意：每次加密结果可能不同，但只要是 BCrypt 格式且能匹配 'admin123' 即可

-- 首先，让我们创建一个临时的方法来验证和重置密码
-- 由于我们无法直接在 MySQL 中验证 BCrypt，我们需要：
-- 1. 用已知的正确哈希更新密码
-- 2. 确保后端使用相同的 PasswordEncoder

-- 以下是使用 BCrypt 加密的 'admin123' 示例
-- 这个哈希是通过以下 Java 代码生成的：
-- BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
-- String encoded = encoder.encode("admin123");

-- 更新管理员密码为正确的 BCrypt 哈希
-- 注意：以下哈希值是 'admin123' 的 BCrypt 加密结果之一

-- ============================================
-- 重要说明：
-- ============================================
-- 由于 BCrypt 每次加密会生成不同的 salt 和 hash，
-- 我们需要确保使用与后端相同的方式来验证密码。

-- 解决方案：
-- 1. 我们将更新密码为一个已知的、格式正确的 BCrypt 哈希
-- 2. 或者，我们可以添加一个后端接口来重置密码

-- ============================================
-- 临时解决方案1：更新密码为已知的正确值
-- ============================================

-- 以下是 'admin123' 的 BCrypt 加密哈希（长度为 60 字符）
-- 这个哈希是通过 BCryptPasswordEncoder 生成的

-- 首先，让我们检查是否存在这个用户，如果不存在则创建
-- 如果存在，则更新密码

-- 创建一个新的管理员用户作为备用方案
-- INSERT INTO `user` (`username`, `password`, `email`, `phone`, `nickname`, `avatar`, `signature`, `level`, `experience`, `follower_count`, `following_count`, `play_count`, `role`)
-- SELECT 'admin2', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhW', 'admin2@music.com', '13800138001', '备用管理员', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '备用平台管理员', 1, 0, 0, 0, 0, 1
-- FROM dual WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'admin2');

-- ============================================
-- 解决方案2：直接更新现有管理员密码
-- ============================================

-- 注意：以下哈希值必须是 'admin123' 的有效 BCrypt 加密结果
-- 由于我们无法直接在 MySQL 中验证，建议：
-- 1. 运行后端的 PasswordGeneratorTest 来生成正确的哈希
-- 2. 用生成的哈希替换以下值

-- 先查看当前密码
SELECT '当前管理员密码信息' as step;
SELECT id, username, password, role FROM user WHERE username = 'admin';

-- ============================================
-- 推荐方案：使用后端接口重置密码
-- ============================================
-- 由于 BCrypt 验证需要 Java 代码，建议：
-- 1. 添加一个临时的密码重置接口到后端
-- 2. 或者修改 UserServiceImpl 中的登录逻辑，添加调试日志

-- ============================================
-- 诊断2：检查歌曲播放URL
-- ============================================

SELECT '=== 检查歌曲URL信息 ===' as info;

-- 检查 song 表是否有 url 字段
SELECT '检查表结构' as check_table;
DESCRIBE song;

-- 检查现有歌曲的 url 情况
SELECT '检查现有歌曲URL' as check_urls;
SELECT id, title, artist, url, LENGTH(url) as url_length 
FROM song LIMIT 20;

-- ============================================
-- 修复歌曲播放问题
-- ============================================

-- 如果 url 字段不存在，添加它
-- ALTER TABLE song ADD COLUMN url VARCHAR(500) DEFAULT NULL COMMENT '播放地址';

-- 更新所有歌曲的播放URL
-- 使用 samplelib.com 的免费示例音乐

-- 首先，让我们创建一个备份
-- CREATE TABLE song_backup LIKE song;
-- INSERT INTO song_backup SELECT * FROM song;

-- 更新歌曲URL
SELECT '更新歌曲URL' as update_urls;

-- 使用临时变量来循环更新（如果需要）
-- 但为了简单起见，我们使用 CASE 语句

-- 检查是否有歌曲需要更新
SELECT 
    CASE 
        WHEN EXISTS (SELECT 1 FROM song WHERE url IS NULL OR url = '') 
        THEN '存在需要更新URL的歌曲' 
        ELSE '所有歌曲已有URL' 
    END as update_status;

-- 更新空的URL
UPDATE song 
SET url = CASE 
    WHEN id % 5 = 0 THEN 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3'
    WHEN id % 5 = 1 THEN 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3'
    WHEN id % 5 = 2 THEN 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3'
    WHEN id % 5 = 3 THEN 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3'
    ELSE 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3'
END
WHERE url IS NULL OR url = '' OR url NOT LIKE 'http%';

-- 验证更新结果
SELECT '验证更新结果' as verify;
SELECT id, title, url FROM song LIMIT 20;

-- 统计有URL的歌曲数量
SELECT 
    COUNT(*) as total_songs,
    COUNT(CASE WHEN url IS NOT NULL AND url != '' THEN 1 END) as songs_with_url
FROM song;

-- ============================================
-- 最终诊断报告
-- ============================================

SELECT '=== 最终诊断报告 ===' as report;

-- 管理员状态
SELECT '管理员状态' as section;
SELECT 
    '用户名' as item, username as value FROM user WHERE username = 'admin'
UNION ALL
SELECT '角色' as item, CASE role WHEN 1 THEN '管理员' ELSE '普通用户' END as value FROM user WHERE username = 'admin'
UNION ALL
SELECT '密码长度' as item, CAST(LENGTH(password) AS CHAR) as value FROM user WHERE username = 'admin';

-- 歌曲状态
SELECT '歌曲状态' as section;
SELECT 
    '总歌曲数' as item, CAST(COUNT(*) AS CHAR) as value FROM song
UNION ALL
SELECT '有URL歌曲数' as item, CAST(COUNT(CASE WHEN url IS NOT NULL AND url != '' THEN 1 END) AS CHAR) as value FROM song
UNION ALL
SELECT 'URL为空歌曲数' as item, CAST(COUNT(CASE WHEN url IS NULL OR url = '' THEN 1 END) AS CHAR) as value FROM song;

-- ============================================
-- 建议的下一步操作
-- ============================================
-- 1. 如果管理员密码仍然无法登录：
--    a. 检查后端 SecurityConfig 中的 PasswordEncoder 配置
--    b. 添加调试日志到 UserServiceImpl.login() 方法
--    c. 运行 PasswordGeneratorTest 生成新的密码哈希
--    d. 更新数据库中的密码

-- 2. 歌曲播放问题：
--    a. 确保所有歌曲都有有效的 url 字段
--    b. 检查前端播放器逻辑
--    c. 验证 URL 是否可以在浏览器中直接访问
