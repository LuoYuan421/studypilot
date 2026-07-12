-- ============================================
-- StudyPilot AI 模块种子数据
-- 功能：初始化 AI API Key + 模型配置（硅基流动）
-- 说明：必须在 ai-module-init.sql 建表之后执行
-- 执行方式：复制全部内容，在 MySQL 命令行或 Navicat 中执行
-- ============================================
USE `ruoyi-vue-pro`;

-- ==================== 1. AI API 密钥 ====================
-- 硅基流动（SiliconFlow），兼容 OpenAI 协议
INSERT IGNORE INTO `ai_api_key` (`id`, `name`, `api_key`, `platform`, `url`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (
  100,
  '硅基流动',
  'sk-fqljmcysjgknhxiyltcnedglpnzlutigglrajjlxjuqmxeos',
  'SiliconFlow',           -- 枚举值：AiPlatformEnum.SILICON_FLOW.getPlatform()
  'https://api.siliconflow.cn',
  0,
  'admin', NOW(), 'admin', NOW(), b'0'
);

-- ==================== 2. AI 模型 ====================

-- 2.1 Chat 模型：DeepSeek-V4-Flash
INSERT IGNORE INTO `ai_model` (`id`, `key_id`, `name`, `model`, `platform`, `type`, `sort`, `status`, `temperature`, `max_tokens`, `max_contexts`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (
  100, 100,
  'DeepSeek-V4-Flash',
  'deepseek-ai/DeepSeek-V4-Flash',
  'SiliconFlow',            -- 枚举值：AiPlatformEnum.SILICON_FLOW.getPlatform() = "SiliconFlow"
  1, -- 聊天
  1, 0,
  NULL, 4096, 10,
  'admin', NOW(), 'admin', NOW(), b'0'
);

-- 2.2 Embedding 模型：BAAI/bge-large-zh-v1.5
INSERT IGNORE INTO `ai_model` (`id`, `key_id`, `name`, `model`, `platform`, `type`, `sort`, `status`, `temperature`, `max_tokens`, `max_contexts`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (
  101, 100,
  'BGE-Embedding',
  'BAAI/bge-large-zh-v1.5',
  'SiliconFlow',            -- 枚举值：AiPlatformEnum.SILICON_FLOW.getPlatform() = "SiliconFlow"
  5, -- 向量
  2, 0,
  NULL, NULL, NULL,
  'admin', NOW(), 'admin', NOW(), b'0'
);
