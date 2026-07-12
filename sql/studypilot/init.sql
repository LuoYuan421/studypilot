-- StudyPilot AI学习成长平台 业务表初始化脚本
--
-- 执行顺序（基于 ruoyi-vue-pro.sql 已有基础表）：
--   1. sql/mysql/ruoyi-vue-pro.sql           ← 平台基础表（system_xxx）
--   2. sql/studypilot/ai-module-init.sql      ← AI 模块表（ai_xxx）
--   3. sql/studypilot/init.sql                ← StudyPilot 业务表（study_xxx） ← 本文件
--   4. sql/studypilot/ai-seed-data.sql        ← AI 种子数据（API Key + 模型）
--   5. sql/studypilot/menu.sql                ← StudyPilot 菜单
--   6. sql/studypilot/rag-menu.sql            ← RAG 知识库问答菜单（可选）
--   7. sql/studypilot/update-record-taskname.sql  ← 学习记录表升级（可选）

CREATE TABLE IF NOT EXISTS `study_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `name` varchar(255) NOT NULL COMMENT '计划名称',
  `description` varchar(1024) DEFAULT NULL COMMENT '计划描述',
  `subject` varchar(128) NOT NULL COMMENT '目标学科',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待开始 1-进行中 2-已完成',
  `creator` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习计划';

CREATE TABLE IF NOT EXISTS `study_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `plan_id` bigint NOT NULL COMMENT '所属计划ID',
  `name` varchar(255) NOT NULL COMMENT '任务名称',
  `description` varchar(1024) DEFAULT NULL COMMENT '任务描述',
  `planned_duration` int DEFAULT NULL COMMENT '计划时长(分钟)',
  `actual_duration` int DEFAULT NULL COMMENT '实际时长(分钟)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待完成 1-进行中 2-已完成',
  `planned_end_time` datetime DEFAULT NULL COMMENT '计划完成时间',
  `creator` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_plan_id` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习任务';

CREATE TABLE IF NOT EXISTS `study_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `task_id` bigint NOT NULL COMMENT '任务ID',
  `task_name` varchar(100) DEFAULT NULL COMMENT '任务名（快照）',
  `duration` int NOT NULL COMMENT '学习时长(分钟)',
  `content` varchar(1024) DEFAULT NULL COMMENT '学习内容',
  `satisfaction` tinyint DEFAULT NULL COMMENT '满意度(1-5)',
  `creator` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 1 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习记录';
