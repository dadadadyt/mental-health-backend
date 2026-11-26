-- 情绪日记表
CREATE TABLE IF NOT EXISTS `emotion_diary` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `diary_date` DATE NOT NULL COMMENT '记录日期',
  `mood_score` TINYINT NOT NULL COMMENT '情绪评分 1-10',
  `dominant_emotion` VARCHAR(20) NOT NULL COMMENT '主要情绪',
  `emotion_triggers` VARCHAR(255) DEFAULT NULL COMMENT '情绪触发因素',
  `diary_content` TEXT COMMENT '日记内容',
  `sleep_quality` TINYINT DEFAULT NULL COMMENT '睡眠质量 1-5',
  `stress_level` TINYINT DEFAULT NULL COMMENT '压力水平 1-5',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_date` (`user_id`, `diary_date`),
  KEY `idx_emotion` (`dominant_emotion`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '情绪日记';

-- 消息表补充联合索引，支撑按会话取最新消息
-- 若索引已存在会报 Duplicate key name，可忽略
ALTER TABLE `consultation_message` ADD INDEX `idx_session_created` (`session_id`, `created_at`);
