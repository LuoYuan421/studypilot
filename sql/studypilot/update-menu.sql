-- ============================================
-- StudyPilot 菜单更新脚本
-- 功能：添加"学习首页" + "数据中心"改名"学习分析"
-- 执行方式：复制全部内容，在 MySQL 命令行或 Navicat 中执行
-- ============================================

-- 第一步：进入数据库
USE `ruoyi-vue-pro`;

-- 第二步：查看当前 StudyPilot 菜单现状（确认用，可先执行看看）
SELECT id, name, sort, path, component FROM system_menu WHERE parent_id = 9000 ORDER BY sort;

-- 第三步：添加"学习首页"菜单（新 ID 9006，排序第一）
INSERT INTO `system_menu` (
  `id`, `name`, `permission`, `type`, `sort`, `parent_id`,
  `path`, `icon`, `component`, `component_name`,
  `status`, `visible`, `keep_alive`, `always_show`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
  9006, '学习首页', '', 2, 1, 9000,
  'home', 'ep:home-filled', 'studypilot/dashboard/index', 'StudyHome',
  0, b'1', b'1', b'1',
  'admin', NOW(), 'admin', NOW(), b'0'
);

-- 第四步：把原来的"数据中心"改名为"学习分析"，更新路径和组件
UPDATE `system_menu`
SET
  `name` = '学习分析',
  `path` = 'statistics',
  `icon` = 'ep:data-analysis',
  `component` = 'studypilot/statistics/index',
  `component_name` = 'StudyStatistics'
WHERE `id` = 9004;

-- 第五步：更新排序（学习计划→2, 学习任务→3, 学习打卡→4, 学习分析→5）
UPDATE `system_menu` SET `sort` = 2 WHERE `id` = 9001;
UPDATE `system_menu` SET `sort` = 3 WHERE `id` = 9002;
UPDATE `system_menu` SET `sort` = 4 WHERE `id` = 9003;
UPDATE `system_menu` SET `sort` = 5 WHERE `id` = 9004;

-- 第六步：确认结果（应该看到 5 条记录，排序 1-5）
SELECT id, name, sort, path, component FROM system_menu WHERE parent_id = 9000 ORDER BY sort;
