-- ============================================
-- StudyPilot RAG 知识库问答菜单
-- 功能：添加 RAG 知识库问答菜单项
-- 说明：须在 menu.sql 之后执行
-- 执行方式：复制全部内容，在 MySQL 命令行或 Navicat 中执行
-- ============================================
USE `ruoyi-vue-pro`;

-- ==================== 1. 添加 RAG 知识库问答子菜单 ====================
INSERT IGNORE INTO `system_menu` (
  `id`, `name`, `permission`, `type`, `sort`, `parent_id`,
  `path`, `icon`, `component`, `component_name`,
  `status`, `visible`, `keep_alive`, `always_show`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
  9006, '知识库问答', 'studypilot:rag:list', 2, 6, 9000,
  'rag', 'ep:collection', 'studypilot/rag/index', 'StudyPilotRag',
  0, b'1', b'1', b'1',
  'admin', NOW(), 'admin', NOW(), b'0'
);

-- ==================== 2. 添加按钮权限 ====================
-- 知识库管理
INSERT IGNORE INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (9501, '知识库查询', 'studypilot:rag:query', 3, 1, 9006, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
INSERT IGNORE INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (9502, '知识库创建', 'studypilot:rag:create', 3, 2, 9006, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
INSERT IGNORE INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (9503, '知识库删除', 'studypilot:rag:delete', 3, 3, 9006, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
-- 文档管理
INSERT IGNORE INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (9504, '文档上传', 'studypilot:rag:upload', 3, 4, 9006, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
INSERT IGNORE INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (9505, '文档删除', 'studypilot:rag:delete-doc', 3, 5, 9006, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
