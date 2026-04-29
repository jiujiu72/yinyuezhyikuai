-- 修复两个问题的 SQL 脚本
-- 1. 管理员登录问题：更新管理员密码为已知的正确值
-- 2. 歌曲播放问题：更新现有歌曲的播放URL

USE user_system;

-- ============================================
-- 问题1：修复管理员密码
-- ============================================

-- 首先查看当前管理员信息
SELECT id, username, password, role FROM user WHERE username = 'admin';

-- 更新管理员密码为 admin123 (使用 BCrypt 加密)
-- 注意：这里的密码需要和后端使用的 PasswordEncoder 匹配
-- 以下是使用 BCryptPasswordEncoder 加密 'admin123' 的示例
-- 实际部署时，请确保使用与后端相同的加密方式生成密码

-- 方案1：使用已知的 BCrypt 哈希值 (admin123)
-- 这个哈希是通过 BCryptPasswordEncoder 生成的
-- 验证方式：passwordEncoder.matches("admin123", encodedPassword)

-- 先更新密码为一个新的已知值
-- 这里使用 BCrypt 加密的 'admin123'
-- 注意：每次加密结果可能不同，但都能匹配

-- 创建一个存储过程来测试密码匹配（可选）
-- 但实际上，我们需要重新生成一个正确的密码

-- ============================================
-- 临时解决方案：重置管理员密码
-- ============================================

-- 方法1：如果你能运行 Java 代码，使用 BCryptPasswordEncoder 生成密码
-- 方法2：使用以下 SQL 先查看，然后我们会在后端添加一个重置密码的接口

-- 先检查用户表结构
DESCRIBE user;

-- ============================================
-- 问题2：修复歌曲播放URL
-- ============================================

-- 查看当前歌曲表结构
DESCRIBE song;

-- 查看现有歌曲的URL情况
SELECT id, title, artist, url FROM song LIMIT 20;

-- 更新现有歌曲的播放URL（使用公共领域的免费音乐）
-- 这些URL来自 samplelib.com，是免费可用的示例音乐

-- 注意：如果 url 字段不存在，需要先添加
-- ALTER TABLE song ADD COLUMN url VARCHAR(500) DEFAULT NULL COMMENT '播放地址';

-- 更新现有歌曲的URL
-- 方式1：使用 samplelib.com 的示例音乐
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3' WHERE id = 1;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3' WHERE id = 2;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3' WHERE id = 3;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3' WHERE id = 4;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3' WHERE id = 5;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3' WHERE id = 6;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3' WHERE id = 7;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3' WHERE id = 8;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3' WHERE id = 9;
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3' WHERE id = 10;

-- 为其他可能存在的歌曲设置默认URL
UPDATE song SET url = 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3' WHERE url IS NULL OR url = '';

-- 验证更新结果
SELECT id, title, artist, url FROM song LIMIT 20;

-- ============================================
-- 验证修复结果
-- ============================================

-- 验证管理员信息
SELECT '管理员信息' as info;
SELECT id, username, role FROM user WHERE username = 'admin';

-- 验证歌曲URL
SELECT '歌曲URL验证' as info;
SELECT id, title, url FROM song WHERE url IS NOT NULL LIMIT 10;

-- ============================================
-- 重要提示：
-- ============================================
-- 管理员密码问题需要后端配合修复
-- 建议：
-- 1. 后端添加一个管理员密码重置接口
-- 2. 或者直接在后端运行 PasswordGeneratorTest 来生成正确的密码
-- 3. 然后用生成的密码哈希更新数据库

-- 临时解决方案：
-- 如果你知道当前密码不工作，可以考虑：
-- 1. 注册一个新用户，然后通过数据库将其 role 改为 1
-- 2. 或者使用后端测试类生成新密码

-- 示例：注册一个新用户，然后提升为管理员
-- INSERT INTO user (username, password, email, role) VALUES 
-- ('newadmin', '这里放BCrypt加密的密码', 'newadmin@music.com', 1);
