-- StudyPilot 学习成长平台 建表脚本
-- 基于 ruoyi-vue-pro 框架

-- 学习计划表
CREATE TABLE IF NOT EXISTS `study_plan` (
    `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '计划ID',
    `user_id`     bigint       NOT NULL DEFAULT 0      COMMENT '用户ID',
    `name`        varchar(128) NOT NULL DEFAULT ''     COMMENT '计划名称',
    `description` varchar(512)          DEFAULT NULL    COMMENT '计划描述',
    `subject`     varchar(128) NOT NULL DEFAULT ''     COMMENT '目标学科/领域',
    `start_time`  datetime     NOT NULL                COMMENT '计划开始时间',
    `end_time`    datetime     NOT NULL                COMMENT '计划结束时间',
    `status`      tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0-进行中，1-已完成，2-已暂停',
    `creator`     varchar(64)           DEFAULT ''      COMMENT '创建者',
    `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)           DEFAULT ''      COMMENT '更新者',
    `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`   bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_study_plan_user_id` (`user_id`),
    INDEX `idx_study_plan_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习计划表';

-- 学习任务表
CREATE TABLE IF NOT EXISTS `study_task` (
    `id`               bigint       NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `user_id`          bigint       NOT NULL DEFAULT 0      COMMENT '用户ID',
    `plan_id`          bigint       NOT NULL DEFAULT 0      COMMENT '关联学习计划ID',
    `name`             varchar(128) NOT NULL DEFAULT ''     COMMENT '任务名称',
    `description`      varchar(512)          DEFAULT NULL    COMMENT '任务描述',
    `planned_duration` int          NOT NULL DEFAULT 0      COMMENT '计划学习时长（分钟）',
    `actual_duration`  int                   DEFAULT NULL    COMMENT '实际学习时长（分钟）',
    `status`           tinyint      NOT NULL DEFAULT 0      COMMENT '状态：0-待完成，1-进行中，2-已完成',
    `planned_end_time` datetime              DEFAULT NULL    COMMENT '计划完成时间',
    `creator`          varchar(64)           DEFAULT ''      COMMENT '创建者',
    `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          varchar(64)           DEFAULT ''      COMMENT '更新者',
    `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`        bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_study_task_plan_id` (`plan_id`),
    INDEX `idx_study_task_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习任务表';

-- 学习记录表（打卡记录）
CREATE TABLE IF NOT EXISTS `study_record` (
    `id`          bigint   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id`     bigint   NOT NULL DEFAULT 0      COMMENT '用户ID',
    `task_id`     bigint   NOT NULL DEFAULT 0      COMMENT '关联任务ID',
    `duration`    int      NOT NULL DEFAULT 0      COMMENT '学习时长（分钟）',
    `content`     varchar(512)      DEFAULT NULL    COMMENT '学习内容描述',
    `satisfaction` tinyint          DEFAULT NULL    COMMENT '满意度（1-5）',
    `creator`     varchar(64)       DEFAULT ''      COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     varchar(64)       DEFAULT ''      COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     bit(1)   NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`   bigint   NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_study_record_user_id` (`user_id`),
    INDEX `idx_study_record_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习记录表';
