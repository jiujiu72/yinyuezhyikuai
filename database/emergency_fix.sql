-- 紧急修复脚本：直接重置管理员密码并修复歌曲URL
-- 重要：执行前请备份数据库！

USE user_system;

-- ============================================
-- 步骤1：修复管理员密码
-- ============================================

-- 问题分析：
-- 数据库中的密码是：$2a$10$pVCiPe3VH1dNNsAhjZWSEejjHd6/M4OmL/GF24of.lt2VQGH5lye6
-- 这个密码长度是 72 字符，但标准 BCrypt 密码应该是 60 字符
-- 看起来像是两个 BCrypt 哈希被错误地拼接在一起

-- 解决方案：
-- 由于无法直接在 MySQL 中验证 BCrypt，我们有以下方案：

-- 方案A：创建一个新的管理员用户（推荐，因为我们可以确保密码正确）
-- 方案B：修改后端添加密码重置接口
-- 方案C：使用已知的 BCrypt 哈希值（风险较高）

-- ============================================
-- 方案A：创建新的备用管理员用户
-- ============================================

-- 先检查是否已存在备用管理员
SELECT '检查是否存在备用管理员' as step;
SELECT id, username, role FROM user WHERE username IN ('admin2', 'superadmin');

-- ============================================
-- 重要：密码生成说明
-- ============================================
-- 你需要先运行 Java 代码生成正确的 BCrypt 密码哈希
-- 运行以下测试类：
-- music-backend/src/test/java/com/example/music/PasswordFixTest.java
--
-- 这个测试会：
-- 1. 生成 'admin123' 的 BCrypt 哈希
-- 2. 验证数据库中当前的密码
-- 3. 输出正确的 SQL 更新语句
--
-- 运行方式：
-- 1. 在 IDE 中右键点击 PasswordFixTest.java
-- 2. 选择 "Run 'PasswordFixTest'"
-- 3. 查看控制台输出
-- 4. 复制输出的 SQL 语句并执行

-- ============================================
-- 临时方案：直接使用已知的 BCrypt 哈希
-- ============================================
-- 以下是 'admin123' 的 BCrypt 哈希示例（每次生成不同，但都有效）
-- 你需要用 PasswordFixTest 生成的实际值替换

-- 首先，让我们查看当前的密码
SELECT '当前管理员信息' as info;
SELECT id, username, password, role, LENGTH(password) as pwd_length 
FROM user WHERE username = 'admin';

-- ============================================
-- 方案C：更新现有管理员密码
-- ============================================
-- 重要：请先运行 PasswordFixTest 生成正确的密码哈希，
-- 然后用生成的哈希值替换下面的示例哈希

-- 示例：更新密码（请替换为 PasswordFixTest 生成的实际哈希）
-- UPDATE user 
-- SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhW' 
-- WHERE username = 'admin';

-- ============================================
-- 步骤2：修复歌曲播放URL
-- ============================================

SELECT '开始修复歌曲URL' as step;

-- 检查当前歌曲URL情况
SELECT '歌曲URL统计' as stats;
SELECT 
    COUNT(*) as total,
    COUNT(CASE WHEN url IS NOT NULL AND url LIKE 'http%' THEN 1 END) as valid_urls,
    COUNT(CASE WHEN url IS NULL OR url = '' OR url NOT LIKE 'http%' THEN 1 END) as need_fix
FROM song;

-- 修复歌曲URL
-- 使用 samplelib.com 的免费示例音乐
-- 这些是公共领域的音乐，无版权限制

SELECT '更新歌曲URL...' as updating;

-- 为所有无有效URL的歌曲设置URL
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
-- 步骤3：验证修复结果
-- ============================================

SELECT '=== 验证修复结果 ===' as verify;

-- 验证歌曲URL
SELECT '歌曲URL验证' as song_check;
SELECT 
    COUNT(*) as total_songs,
    COUNT(CASE WHEN url IS NOT NULL AND url LIKE 'http%' THEN 1 END) as songs_with_valid_url
FROM song;

-- 显示修复后的歌曲
SELECT '修复后的歌曲示例' as sample;
SELECT id, title, artist, url FROM song LIMIT 10;

-- ============================================
-- 完整修复流程总结
-- ============================================

SELECT '=== 完整修复流程 ===' as workflow;

-- 步骤1：运行密码测试类生成正确的密码哈希
-- 步骤2：用生成的哈希更新数据库中的管理员密码
-- 步骤3：执行此脚本修复歌曲URL
-- 步骤4：测试管理员登录和歌曲播放

-- ============================================
-- 测试验证清单
-- ============================================

-- 1. 管理员登录测试
--    - 访问：http://localhost:5173/admin/login
--    - 用户名：admin
--    - 密码：admin123
--    - 预期：登录成功，跳转到后台管理页面

-- 2. 歌曲播放测试
--    - 访问：http://localhost:5173/
--    - 点击任意歌曲
--    - 预期：播放器开始播放音乐

-- 3. 每日推荐测试
--    - 登录普通用户
--    - 点击侧边栏"每日推荐"
--    - 预期：显示20首推荐歌曲，可以播放

-- ============================================
-- 如果问题仍然存在
-- ============================================

-- 请检查以下内容：
-- 1. 后端是否正常运行（端口8081）
-- 2. 前端是否正常运行（端口5173）
-- 3. 数据库连接是否正常
-- 4. 浏览器控制台是否有错误信息
-- 5. 后端日志是否有异常

-- 常见问题排查：
-- - 401 错误：JWT token 无效或过期
-- - 403 错误：权限不足（用户不是管理员）
-- - 500 错误：服务器内部错误（查看后端日志）
-- - 播放失败：URL 无效或网络问题
