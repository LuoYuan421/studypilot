#!/usr/bin/env python3
"""为所有 AI 模块表添加 tenant_id 列"""
import pymysql

DB_CONFIG = {
    'host': '127.0.0.1',
    'port': 3306,
    'user': 'root',
    'password': '700421',
    'database': 'ruoyi-vue-pro',
    'charset': 'utf8mb4'
}

TABLES = [
    'ai_api_key', 'ai_chat', 'ai_chat_conversation', 'ai_chat_message',
    'ai_chat_role', 'ai_image', 'ai_knowledge', 'ai_knowledge_document',
    'ai_knowledge_segment', 'ai_message', 'ai_mind_map', 'ai_model',
    'ai_music', 'ai_tool', 'ai_workflow', 'ai_write'
]

def main():
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()

    success = 0
    failed = 0
    for t in TABLES:
        try:
            cursor.execute(f"ALTER TABLE `{t}` ADD COLUMN `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号';")
            conn.commit()
            print(f'  OK: {t}')
            success += 1
        except Exception as e:
            if "Duplicate column" in str(e):
                print(f'  EXISTS: {t} (already has tenant_id)')
                success += 1
            else:
                print(f'  FAIL: {t} - {e}')
                failed += 1

    cursor.close()
    conn.close()
    print(f'\nResult: {success} OK, {failed} failed')

if __name__ == '__main__':
    main()
