#!/usr/bin/env python3
"""Execute AI module SQL initialization script - simple version."""
import pymysql

DB_CONFIG = {
    'host': '127.0.0.1',
    'port': 3306,
    'user': 'root',
    'password': '700421',
    'database': 'ruoyi-vue-pro',
    'charset': 'utf8mb4'
}

SQL_FILE = r'C:\Users\zhouqilin\Desktop\myproject\Pr2.Studypilot\ruoyi-vue-pro-jdk25\sql\studypilot\ai-module-init.sql'

def main():
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()

    with open(SQL_FILE, 'r', encoding='utf-8') as f:
        content = f.read()

    # Simple approach: execute the whole script as a multi-statement
    # Remove comment lines first
    lines = []
    for line in content.split('\n'):
        stripped = line.strip()
        if stripped.startswith('--') or stripped.startswith('/*') or stripped == '':
            continue
        lines.append(line)

    clean_sql = '\n'.join(lines)

    # Split by semicolons
    statements = [s.strip() for s in clean_sql.split(';') if s.strip()]

    success = 0
    failed = 0
    for stmt in statements:
        try:
            cursor.execute(stmt)
            conn.commit()
            # Extract table name
            import re
            m = re.search(r'CREATE\s+TABLE.*?`?(\w+)`?\s*\(', stmt, re.IGNORECASE | re.DOTALL)
            name = m.group(1) if m else stmt[:50]
            print(f'  OK: {name}')
            success += 1
        except Exception as e:
            if "already exists" in str(e):
                print(f'  EXISTS (skipped)')
                success += 1
            else:
                print(f'  FAIL: {e}')
                failed += 1

    cursor.close()
    conn.close()
    print(f'\nResult: {success} OK, {failed} failed')

if __name__ == '__main__':
    main()
