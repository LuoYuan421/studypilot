-- ============================================
-- StudyPilot 数据库更新脚本
-- 功能：学习记录表添加 task_name 字段（任务名快照）
-- 执行方式：复制全部内容，在 MySQL 命令行或 Navicat 中执行
-- ============================================

-- 第一步：进入数据库
USE `ruoyi-vue-pro`;

-- 第二步：查看当前 study_record 表结构（确认用）
DESCRIBE study_record;

-- 第三步：添加 task_name 字段
ALTER TABLE study_record ADD COLUMN task_name VARCHAR(100) DEFAULT NULL COMMENT '任务名（快照）' AFTER task_id;

-- 第四步：确认结果
DESCRIBE study_record;
