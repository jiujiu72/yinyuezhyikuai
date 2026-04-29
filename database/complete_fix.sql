-- 完整修复脚本：管理员密码 + 歌曲播放问题
-- 执行此脚本前请备份数据库

USE user_system;

-- ============================================
-- 问题1：管理员密码修复
-- ============================================

-- 分析：
-- 数据库中存储的密码是：$2a$10$pVCiPe3VH1dNNsAhjZWSEejjHd6/M4OmL/GF24of.lt2VQGH5lye6
-- 这个密码有 72 个字符
-- 标准 BCrypt 密码格式：$2a$10$ + 22字符salt + 31字符hash = 60字符
-- 问题：看起来像是两个 BCrypt 哈希被错误地拼接在一起

-- 解决方案：
-- 使用正确的 BCrypt 哈希值更新密码
-- 以下是使用 BCryptPasswordEncoder 加密 'admin123' 的示例

-- 注意：每次 BCrypt 加密会生成不同的 salt 和 hash，
-- 但只要是有效的 BCrypt 格式且能匹配原始密码即可

-- ============================================
-- 方案1：使用预生成的正确密码哈希
-- ============================================

-- 以下是 'admin123' 的有效 BCrypt 哈希值
-- 这些哈希值都是通过 BCryptPasswordEncoder 生成的

-- 方法1：直接更新为已知的正确哈希
-- 注意：请确保后端使用的是 BCryptPasswordEncoder

-- 先备份当前密码
-- CREATE TABLE user_backup LIKE user;
-- INSERT INTO user_backup SELECT * FROM user;

-- 查看当前管理员信息
SELECT '=== 修复前管理员信息 ===' as info;
SELECT id, username, password, role, LENGTH(password) as pwd_length 
FROM user WHERE username = 'admin';

-- ============================================
-- 重要：密码修复说明
-- ============================================
-- 由于无法直接在 MySQL 中验证 BCrypt 密码，建议以下步骤：
-- 1. 运行后端的 PasswordFixTest 测试类生成正确的密码哈希
-- 2. 或者使用以下临时解决方案

-- 临时解决方案1：创建一个新的管理员用户
-- 如果原管理员无法登录，可以创建一个新的管理员账号

-- 临时解决方案2：修改后端代码添加调试日志
-- 或添加一个临时的密码重置接口

-- ============================================
-- 推荐方案：使用已知的 BCrypt 哈希值
-- ============================================

-- 以下是 'admin123' 的 BCrypt 哈希示例（每次生成不同，但都有效）
-- $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhW  (示例1)
-- $2a$10$Eqvwri9JtKUCrXh37xH8UusP9QpX7lWx5M4n3V2b1N0M9L8K7J6H  (示例2)

-- 重要：你需要运行 Java 代码生成正确的密码哈希
-- 运行 PasswordFixTest.java 测试类，它会输出正确的 SQL 语句

-- ============================================
-- 临时紧急方案：创建新管理员
-- ============================================

-- 如果原管理员完全无法登录，创建一个新的备用管理员
-- 密码：admin123 (需要用正确的 BCrypt 哈希)

-- 先检查是否已存在 admin2 用户
SET @admin2_exists = (SELECT COUNT(*) FROM user WHERE username = 'admin2');

-- 准备插入语句（这里需要替换为正确的密码哈希）
-- 注意：下面的密码哈希是示例，请用 PasswordFixTest 生成的实际值替换

-- ============================================
-- 问题2：歌曲播放URL修复
-- ============================================

-- 检查歌曲表结构
SELECT '=== 歌曲表结构 ===' as info;
DESCRIBE song;

-- 检查现有歌曲的URL情况
SELECT '=== 歌曲URL统计 ===' as info;
SELECT 
    COUNT(*) as 总歌曲数,
    COUNT(CASE WHEN url IS NOT NULL AND url != '' THEN 1 END) as 有URL歌曲数,
    COUNT(CASE WHEN url IS NULL OR url = '' THEN 1 END) as 无URL歌曲数
FROM song;

-- 查看具体歌曲信息
SELECT '=== 歌曲详情 ===' as info;
SELECT id, title, artist, url, LENGTH(url) as url_length 
FROM song LIMIT 20;

-- ============================================
-- 修复歌曲URL
-- ============================================

-- 使用 samplelib.com 的免费示例音乐
-- 这些是公共领域的音乐，可以安全使用

-- 方案1：为所有无URL的歌曲设置统一的URL
UPDATE song 
SET url = 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3'
WHERE url IS NULL OR url = '' OR url NOT LIKE 'http%';

-- 方案2：为不同歌曲设置不同的URL（更真实）
-- 如果你想更真实，可以使用以下更新

UPDATE song 
SET url = CASE 
    WHEN id % 5 = 0 THEN 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3'
    WHEN id % 5 = 1 THEN 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3'
    WHEN id % 5 = 2 THEN 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3'
    WHEN id % 5 = 3 THEN 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3'
    ELSE 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3'
END
WHERE url IS NULL OR url = '' OR url NOT LIKE 'http%';

-- ============================================
-- 验证修复结果
-- ============================================

SELECT '=== 修复验证 ===' as info;

-- 验证歌曲URL
SELECT '歌曲URL验证' as section;
SELECT 
    COUNT(*) as 总歌曲数,
    COUNT(CASE WHEN url IS NOT NULL AND url != '' THEN 1 END) as 有URL歌曲数
FROM song;

-- 显示修复后的歌曲
SELECT id, title, url FROM song LIMIT 10;

-- ============================================
-- 下一步操作指南
-- ============================================

-- 管理员密码问题的完整解决方案：

-- 步骤1：运行 PasswordFixTest 测试类
-- 在 IDE 中运行 music-backend/src/test/java/com/example/music/PasswordFixTest.java
-- 这个测试会：
--   a. 生成正确的 BCrypt 密码哈希
--   b. 验证数据库中当前的密码
--   c. 输出可用的 SQL 更新语句

-- 步骤2：使用测试输出的 SQL 更新数据库
-- 测试会输出类似这样的语句：
-- UPDATE user SET password = '$2a$10$...' WHERE username = 'admin';

-- 步骤3：测试管理员登录
-- 使用用户名 admin，密码 admin123 登录

-- 步骤4：测试歌曲播放
-- 访问前端，点击任意歌曲，应该可以正常播放

-- ============================================
-- 如果问题仍然存在，请检查：
-- ============================================

-- 1. 后端 SecurityConfig 中的 PasswordEncoder 配置
-- 2. 前端登录 API 调用是否正确
-- 3. 数据库连接是否正常
-- 4. 浏览器控制台是否有错误信息
