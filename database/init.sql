-- 创建数据库
CREATE DATABASE IF NOT EXISTS user_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 使用数据库
USE user_system;

-- 创建用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码（BCrypt加密）',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像URL',
  `signature` varchar(200) DEFAULT NULL COMMENT '个性签名',
  `level` int(11) DEFAULT '1' COMMENT '等级',
  `experience` int(11) DEFAULT '0' COMMENT '经验值',
  `follower_count` int(11) DEFAULT '0' COMMENT '粉丝数',
  `following_count` int(11) DEFAULT '0' COMMENT '关注数',
  `play_count` int(11) DEFAULT '0' COMMENT '播放次数',
  `role` tinyint(4) DEFAULT '0' COMMENT '角色：0-普通用户，1-管理员',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建歌曲表
DROP TABLE IF EXISTS `song`;
CREATE TABLE `song` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) NOT NULL COMMENT '歌曲名称',
  `artist` varchar(200) NOT NULL COMMENT '歌手名称',
  `album` varchar(200) DEFAULT NULL COMMENT '专辑名称',
  `cover` varchar(500) DEFAULT NULL COMMENT '封面URL',
  `url` varchar(500) DEFAULT NULL COMMENT '播放地址',
  `lyrics` text COMMENT '歌词',
  `duration` int(11) DEFAULT '0' COMMENT '时长（秒）',
  `play_count` int(11) DEFAULT '0' COMMENT '播放次数',
  `like_count` int(11) DEFAULT '0' COMMENT '喜欢次数',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌曲表';

-- 创建歌单表
DROP TABLE IF EXISTS `playlist`;
CREATE TABLE `playlist` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '创建者ID',
  `title` varchar(200) NOT NULL COMMENT '歌单名称',
  `cover` varchar(500) DEFAULT NULL COMMENT '封面URL',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `play_count` int(11) DEFAULT '0' COMMENT '播放次数',
  `collect_count` int(11) DEFAULT '0' COMMENT '收藏次数',
  `type` tinyint(4) DEFAULT '0' COMMENT '类型：0-用户创建，1-官方推荐',
  `is_public` tinyint(4) DEFAULT '1' COMMENT '是否公开：0-私有，1-公开',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌单表';

-- 创建歌单歌曲关联表
DROP TABLE IF EXISTS `playlist_song`;
CREATE TABLE `playlist_song` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `playlist_id` bigint(20) NOT NULL COMMENT '歌单ID',
  `song_id` bigint(20) NOT NULL COMMENT '歌曲ID',
  `order_num` int(11) DEFAULT '0' COMMENT '排序',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_playlist_song` (`playlist_id`, `song_id`),
  KEY `idx_playlist_id` (`playlist_id`),
  KEY `idx_song_id` (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌单歌曲关联表';

-- 创建用户收藏表（喜欢的歌曲）
DROP TABLE IF EXISTS `user_like`;
CREATE TABLE `user_like` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `song_id` bigint(20) NOT NULL COMMENT '歌曲ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_song` (`user_id`, `song_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_song_id` (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 创建用户歌单收藏表
DROP TABLE IF EXISTS `user_collect_playlist`;
CREATE TABLE `user_collect_playlist` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `playlist_id` bigint(20) NOT NULL COMMENT '歌单ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_playlist` (`user_id`, `playlist_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_playlist_id` (`playlist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户歌单收藏表';

-- 创建播放历史表
DROP TABLE IF EXISTS `play_history`;
CREATE TABLE `play_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `song_id` bigint(20) NOT NULL COMMENT '歌曲ID',
  `play_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '播放时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_song_id` (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='播放历史表';

-- 创建用户关注表
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '关注者ID',
  `followed_user_id` bigint(20) NOT NULL COMMENT '被关注者ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_follow` (`user_id`, `followed_user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_followed_user_id` (`followed_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注表';

-- 创建排行榜表
DROP TABLE IF EXISTS `rank_list`;
CREATE TABLE `rank_list` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) NOT NULL COMMENT '排行榜名称',
  `cover` varchar(500) DEFAULT NULL COMMENT '封面URL',
  `type` varchar(50) NOT NULL COMMENT '类型：hot-热歌榜，new-新歌榜，original-原创榜等',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排行榜表';

-- 创建排行榜歌曲关联表
DROP TABLE IF EXISTS `rank_list_song`;
CREATE TABLE `rank_list_song` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rank_list_id` bigint(20) NOT NULL COMMENT '排行榜ID',
  `song_id` bigint(20) NOT NULL COMMENT '歌曲ID',
  `rank_num` int(11) NOT NULL COMMENT '排名',
  `score` int(11) DEFAULT '0' COMMENT '分数',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rank_song` (`rank_list_id`, `song_id`),
  KEY `idx_rank_list_id` (`rank_list_id`),
  KEY `idx_song_id` (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排行榜歌曲关联表';

-- 插入示例数据
-- 插入管理员账号 (密码: admin123, 使用BCrypt加密)
INSERT INTO `user` (`username`, `password`, `email`, `phone`, `nickname`, `avatar`, `signature`, `level`, `experience`, `follower_count`, `following_count`, `play_count`, `role`) VALUES
('admin', '$2a$10$pVCiPe3VH1dNNsAhjZWSEejjHd6/M4OmL/GF24of.lt2VQGH5lye6', 'admin@music.com', '13800138000', '系统管理员', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '平台系统管理员', 1, 0, 0, 0, 0, 1);

-- 插入示例歌曲（添加播放URL以便音乐可以正常播放）
-- 使用 samplelib.com 的免费示例音乐（公共领域，无版权限制）
INSERT INTO `song` (`title`, `artist`, `album`, `cover`, `url`, `duration`, `play_count`, `like_count`, `status`) VALUES
('晴天', '周杰伦', '叶惠美', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3', 269, 1000000, 50000, 1),
('七里香', '周杰伦', '七里香', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3', 299, 900000, 45000, 1),
('稻香', '周杰伦', '魔杰座', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3', 223, 800000, 40000, 1),
('青花瓷', '周杰伦', '我很忙', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3', 239, 750000, 38000, 1),
('告白气球', '周杰伦', '周杰伦的床边故事', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3', 215, 950000, 48000, 1),
('夜曲', '周杰伦', '十一月的萧邦', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-15s.mp3', 225, 850000, 42000, 1),
('菊花台', '周杰伦', '依然范特西', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-12s.mp3', 293, 700000, 35000, 1),
('以父之名', '周杰伦', '叶惠美', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-9s.mp3', 327, 650000, 32000, 1),
('双截棍', '周杰伦', '范特西', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-6s.mp3', 200, 600000, 30000, 1),
('龙卷风', '周杰伦', 'Jay', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'https://samplelib.com/lib/preview/mp3/sample-3s.mp3', 256, 550000, 28000, 1);

-- 插入示例歌单
INSERT INTO `playlist` (`user_id`, `title`, `cover`, `description`, `play_count`, `collect_count`, `type`, `is_public`) VALUES
(0, '华语经典金曲', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '精选华语乐坛经典歌曲，回忆那些年的美好时光', 50000, 10000, 1, 1),
(0, '周杰伦精选集', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '周杰伦最受欢迎的歌曲合集，陪你走过青春岁月', 80000, 15000, 1, 1),
(0, '热门歌曲推荐', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '当下最热门的歌曲，让你紧跟潮流', 100000, 20000, 1, 1),
(0, '深夜治愈系', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '深夜里最适合听的治愈系歌曲，抚慰你的心灵', 30000, 8000, 1, 1),
(0, '运动健身歌单', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', '运动健身时最适合听的动感歌曲，让你充满活力', 25000, 6000, 1, 1);

-- 插入歌单歌曲关联
INSERT INTO `playlist_song` (`playlist_id`, `song_id`, `order_num`) VALUES
(1, 1, 1),
(1, 2, 2),
(1, 3, 3),
(1, 4, 4),
(1, 5, 5),
(2, 1, 1),
(2, 2, 2),
(2, 3, 3),
(2, 4, 4),
(2, 5, 5),
(2, 6, 6),
(2, 7, 7),
(2, 8, 8),
(2, 9, 9),
(2, 10, 10),
(3, 5, 1),
(3, 1, 2),
(3, 4, 3),
(3, 3, 4),
(3, 6, 5);

-- 插入排行榜
INSERT INTO `rank_list` (`title`, `cover`, `type`, `description`) VALUES
('热歌榜', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'hot', '基于用户播放、分享、收藏等数据综合计算的热门歌曲排行榜'),
('新歌榜', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'new', '最新发行的歌曲排行榜，让你第一时间听到新歌'),
('原创榜', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'original', '原创音乐作品排行榜，支持原创音乐'),
('飙升榜', 'https://p1.music.126.net/6y-UleORITEDbvrOLV0Q8A==/5639395138885805.jpg', 'soar', '播放量增长最快的歌曲排行榜');

-- 插入排行榜歌曲关联
INSERT INTO `rank_list_song` (`rank_list_id`, `song_id`, `rank_num`, `score`) VALUES
(1, 1, 1, 9999),
(1, 5, 2, 9800),
(1, 2, 3, 9500),
(1, 6, 4, 9200),
(1, 3, 5, 8900),
(1, 4, 6, 8700),
(1, 7, 7, 8500),
(1, 8, 8, 8200),
(1, 9, 9, 8000),
(1, 10, 10, 7800),
(2, 5, 1, 9900),
(2, 1, 2, 9700),
(2, 4, 3, 9500),
(2, 3, 4, 9300),
(2, 6, 5, 9100),
(3, 8, 1, 9800),
(3, 9, 2, 9600),
(3, 10, 3, 9400),
(3, 1, 4, 9200),
(3, 5, 5, 9000),
(4, 5, 1, 9999),
(4, 1, 2, 9800),
(4, 4, 3, 9600),
(4, 6, 4, 9400),
(4, 3, 5, 9200);
