-- 重要：在执行此脚本之前，请先运行 PasswordFixTest 生成正确的密码哈希
-- 然后用生成的哈希值替换下面的示例哈希

USE user_system;

-- ============================================
-- 步骤1：修复管理员密码
-- ============================================

-- 首先查看当前管理员信息
SELECT '=== 修复前管理员信息 ===' as info;
SELECT id, username, password, role, LENGTH(password) as pwd_length 
FROM user WHERE username = 'admin';

-- ============================================
-- 重要：密码更新说明
-- ============================================
-- 你需要先运行 Java 测试类生成正确的密码哈希：
-- 1. 打开 IDE
-- 2. 运行 music-backend/src/test/java/com/example/music/PasswordFixTest.java
-- 3. 复制控制台输出的 SQL 更新语句
-- 4. 执行那个 SQL 语句来更新密码

-- 示例：更新密码（请用测试类生成的实际哈希替换下面的示例）
-- UPDATE user 
-- SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhW' 
-- WHERE username = 'admin';

-- ============================================
-- 步骤2：修复歌曲播放URL
-- ============================================

SELECT '=== 修复歌曲URL ===' as step;

-- 检查当前歌曲URL情况
SELECT '歌曲URL统计' as stats;
SELECT 
    COUNT(*) as 总歌曲数,
    COUNT(CASE WHEN url IS NOT NULL AND url LIKE 'http%' THEN 1 END) as 有有效URL歌曲数,
    COUNT(CASE WHEN url IS NULL OR url = '' OR url NOT LIKE 'http%' THEN 1 END) as 需要修复歌曲数
FROM song;

-- 查看需要修复的歌曲
SELECT '需要修复的歌曲示例' as example;
SELECT id, title, artist, url FROM song 
WHERE url IS NULL OR url = '' OR url NOT LIKE 'http%'
LIMIT 10;

-- ============================================
-- 执行修复：为所有无有效URL的歌曲设置播放地址
-- ============================================

-- 使用 samplelib.com 的免费示例音乐
-- 这些音乐是公共领域的，可以安全使用

-- 方案A：使用不同的URL让播放更真实
UPDATE song 
SET url = CASE 
    WHEN id % 5 = 0 THEN 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3'
    WHEN id % 5 = 1 THEN 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3'
    WHEN id % 5 = 2 THEN 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3'
    WHEN id % 5 = 3 THEN 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3'
    ELSE 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3'
END
WHERE url IS NULL OR url = '' OR url NOT LIKE 'http%';

-- 方案B：如果只想使用一个统一的URL
-- UPDATE song 
-- SET url = 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3'
-- WHERE url IS NULL OR url = '' OR url NOT LIKE 'http%';

-- ============================================
-- 步骤3：验证修复结果
-- ============================================

SELECT '=== 修复验证 ===' as verify;

-- 验证歌曲URL
SELECT '歌曲URL验证' as song_check;
SELECT 
    COUNT(*) as 总歌曲数,
    COUNT(CASE WHEN url IS NOT NULL AND url LIKE 'http%' THEN 1 END) as 有有效URL歌曲数
FROM song;

-- 显示修复后的歌曲
SELECT '修复后的歌曲示例' as sample_after;
SELECT id, title, artist, url FROM song LIMIT 10;

-- ============================================
-- 步骤4：完整测试流程
-- ============================================

SELECT '=== 完整测试流程 ===' as test_flow;

-- 测试清单：
-- 1. 运行 PasswordFixTest 生成正确的密码哈希
-- 2. 执行生成的 SQL 更新管理员密码
-- 3. 执行此脚本修复歌曲URL
-- 4. 测试管理员登录
-- 5. 测试歌曲播放

-- ============================================
-- 可选：创建备用管理员账号
-- ============================================

-- 如果主管理员账号仍然无法登录，可以创建一个备用管理员
-- 注意：请先运行 PasswordFixTest 生成正确的密码哈希

-- 示例创建备用管理员（请用实际哈希替换）：
-- INSERT INTO `user` (`username`, `password`, `email`, `phone`, `nickname`, `avatar`, `signature`, `level`, `experience`, `follower_count`, `following_count`, `play_count`, `role`)
-- SELECT 'admin2', '$2a$10$...', 'admin2@music.com', '13800138001', '备用管理员', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '备用平台管理员', 1, 0, 0, 0, 0, 1
-- FROM dual WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'admin2');

-- ============================================
-- 故障排查指南
-- ============================================

-- 如果管理员登录仍然失败，请检查：
-- 1. 数据库连接是否正常
-- 2. 后端服务是否正常运行（端口8081）
-- 3. 浏览器控制台是否有错误信息
-- 4. 后端日志是否有异常

-- 如果歌曲播放仍然失败，请检查：
-- 1. 数据库中 song 表的 url 字段是否有值
-- 2. 浏览器中能否直接访问这些 URL
-- 3. 播放器组件是否正确加载
-- 4. 网络是否允许访问 samplelib.com

-- ============================================
-- 最终验证
-- ============================================

SELECT '=== 最终状态 ===' as final_status;

-- 管理员状态
SELECT '管理员状态' as admin_status;
SELECT 
    '用户名' as item, username as value FROM user WHERE username = 'admin'
UNION ALL
SELECT '角色' as item, CASE role WHEN 1 THEN '管理员' ELSE '普通用户' END as value FROM user WHERE username = 'admin'
UNION ALL
SELECT '密码长度' as item, CAST(LENGTH(password) AS CHAR) as value FROM user WHERE username = 'admin';

-- 歌曲状态
SELECT '歌曲状态' as song_status;
SELECT 
    '总歌曲数' as item, CAST(COUNT(*) AS CHAR) as value FROM song
UNION ALL
SELECT '有有效URL歌曲数' as item, CAST(COUNT(CASE WHEN url IS NOT NULL AND url LIKE 'http%' THEN 1 END) AS CHAR) as value FROM song;
