#!/usr/bin/env python3
"""Check AI module tables."""
import pymysql

conn = pymysql.connect(host='127.0.0.1', port=3306, user='root', password='700421', database='ruoyi-vue-pro', charset='utf8mb4')
cursor = conn.cursor()

cursor.execute("SHOW TABLES LIKE 'ai_%'")
tables = cursor.fetchall()
print(f"Found {len(tables)} AI tables:")
for t in sorted(tables):
    cursor.execute(f"SELECT COUNT(*) FROM `{t[0]}`")
    cnt = cursor.fetchone()[0]
    print(f"  {t[0]} ({cnt} rows)")

cursor.close()
conn.close()
