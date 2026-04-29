-- 更多示例音乐数据（包含有效的播放URL）
-- 使用免费/公共领域的音乐资源

USE user_system;

-- 插入更多示例歌曲（使用免费音乐资源的URL）
-- 注意：以下URL仅作为示例，请根据实际情况替换为有效的音乐URL

-- 第一组：使用 samplelib.com 的示例音乐
INSERT INTO `song` (`title`, `artist`, `album`, `cover`, `url`, `duration`, `play_count`, `like_count`, `status`) VALUES
('Synth Melody Short', 'Sample Artist', 'Sample Album Vol.1', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3', 3, 100, 20, 1),
('Synth Melody Medium', 'Sample Artist', 'Sample Album Vol.1', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3', 6, 150, 30, 1),
('Drum Background', 'Drum Master', 'Rhythm Collection', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3', 9, 200, 40, 1),
('Flute Ensemble', 'Flute Player', 'Classical Flute', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3', 12, 250, 50, 1),
('Awesome Music', 'Creative Composer', 'Modern Beats', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3', 15, 300, 60, 1);

-- 第二组：模拟更多真实歌曲数据
-- 使用一些公共领域或免费音乐的示例
INSERT INTO `song` (`title`, `artist`, `album`, `cover`, `url`, `duration`, `play_count`, `like_count`, `status`) VALUES
('Moonlight Sonata', 'Beethoven', 'Classical Masterpieces', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3', 360, 5000, 1200, 1),
('Fur Elise', 'Beethoven', 'Piano Classics', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3', 195, 4500, 1100, 1),
('Turkish March', 'Mozart', 'Classical Hits', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3', 210, 4000, 900, 1),
('Eine Kleine Nachtmusik', 'Mozart', 'Orchestra Classics', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3', 320, 3500, 800, 1),
('Canon in D', 'Pachelbel', 'Baroque Classics', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3', 300, 6000, 1500, 1);

-- 第三组：更多流行风格模拟歌曲
INSERT INTO `song` (`title`, `artist`, `album`, `cover`, `url`, `duration`, `play_count`, `like_count`, `status`) VALUES
('Summer Vibes', 'DJ Sunshine', 'Beach Party Mix', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3', 210, 8000, 2000, 1),
('Night Drive', 'Neon Lights', 'Electronic Dreams', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3', 240, 7500, 1800, 1),
('Morning Coffee', 'Jazz Cafe', 'Chill Lounge', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3', 270, 6500, 1600, 1),
('Rainy Day', 'Acoustic Soul', 'Soft Melodies', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3', 225, 5500, 1400, 1),
('Starlight', 'Cosmic Band', 'Space Journey', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3', 255, 7000, 1700, 1);

-- 第四组：更多风格的歌曲
INSERT INTO `song` (`title`, `artist`, `album`, `cover`, `url`, `duration`, `play_count`, `like_count`, `status`) VALUES
('Rock Anthem', 'Thunder Band', 'Rock Legends', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3', 240, 9000, 2200, 1),
('Blues Feeling', 'Blue Note', 'Deep Blues', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3', 280, 4800, 1300, 1),
('Hip Hop Beats', 'Urban Flow', 'Street Rhythms', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3', 195, 8500, 2100, 1),
('Country Road', 'Nashville Star', 'Country Hits', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3', 220, 5200, 1450, 1),
('Reggae Vibes', 'Island Rhythm', 'Tropical Beats', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3', 235, 6200, 1550, 1);

-- 将新歌添加到推荐歌单中
-- 首先获取所有新歌的ID，然后添加到歌单

-- 注意：以下假设歌单ID为1,2,3等，请根据实际情况调整
-- 这里我们创建一个存储过程来添加随机歌曲到歌单

-- 先查看现有的歌曲数量
-- SELECT COUNT(*) FROM song;

-- 将新歌添加到"热门歌曲推荐"歌单（假设歌单ID为3）
-- INSERT INTO `playlist_song` (`playlist_id`, `song_id`, `order_num`) 
-- SELECT 3, id, FLOOR(RAND() * 100) FROM song WHERE id > 10 LIMIT 10;

-- 提示：
-- 1. 以上URL使用了 samplelib.com 的示例音乐，这些是免费可用的
-- 2. 你可以替换为你自己的音乐文件URL
-- 3. 要添加更多真实音乐，可以考虑：
--    - 使用免费音乐网站如：Pixabay Music, Free Music Archive, Jamendo等
--    - 下载音乐文件到本地服务器并提供本地URL
--    - 使用云存储服务如阿里云OSS、腾讯云COS等存储音乐文件

-- 如果你有自己的音乐文件，可以使用以下格式的URL：
-- 本地文件：http://localhost:8080/files/music/song1.mp3
-- 云存储：https://your-bucket.oss-cn-hangzhou.aliyuncs.com/music/song1.mp3

-- 关于音乐版权的重要提示：
-- 请确保你使用的音乐有合法的使用权
-- 推荐使用以下免费/公共领域音乐资源：
-- 1. Pixabay Music - https://pixabay.com/music/ (免费商用，无需署名)
-- 2. Free Music Archive - https://freemusicarchive.org/ (Creative Commons许可)
-- 3. Jamendo - https://www.jamendo.com/ (独立音乐人作品)
-- 4. Musopen - https://musopen.org/ (古典音乐，公共领域)
-- 5. Internet Archive - https://archive.org/details/audio (大量音频资源)
