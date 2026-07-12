package cn.iocoder.yudao.module.studypilot.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * StudyPilot 错误码枚举类
 */
public interface ErrorCodeConstants {

    // ========== 学习计划 1-001-001-000 ==========
    ErrorCode STUDY_PLAN_NOT_EXISTS = new ErrorCode(1_001_001_000, "学习计划不存在");
    ErrorCode STUDY_PLAN_STATUS_CANNOT_UPDATE_TASK = new ErrorCode(1_001_001_001, "学习计划已暂停或已完成，无法操作任务");

    // ========== 学习任务 1-001-002-000 ==========
    ErrorCode STUDY_TASK_NOT_EXISTS = new ErrorCode(1_001_002_000, "学习任务不存在");
    ErrorCode STUDY_TASK_CANNOT_PUNCH_IN = new ErrorCode(1_001_002_001, "任务已完成，无法重复打卡");

    // ========== 学习记录 1-001-003-000 ==========
    ErrorCode STUDY_RECORD_NOT_EXISTS = new ErrorCode(1_001_003_000, "学习记录不存在");

    // ========== AI 相关 1-001-004-000 ==========
    ErrorCode AI_CHAT_FAILED = new ErrorCode(1_001_004_000, "AI对话失败");

    // ========== RAG 知识库 1-001-005-000 ==========
    ErrorCode KNOWLEDGE_EMBEDDING_MODEL_NOT_CONFIGURED = new ErrorCode(1_001_005_000,
            "未配置向量模型，请先到 AI → 模型管理 启用一个向量模型（Embedding）");
    ErrorCode KNOWLEDGE_DOCUMENT_FILE_READ_FAIL = new ErrorCode(1_001_005_001, "文件内容读取失败，请确认文件格式正确");
    ErrorCode KNOWLEDGE_DOCUMENT_FILE_EMPTY = new ErrorCode(1_001_005_002, "上传文件内容为空");
}
