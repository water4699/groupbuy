"""
数据库连接配置
与 Spring Boot 的 application.yml 保持一致
"""

DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '1234',
    'database': 'groupbuy',
    'charset': 'utf8mb4'
}

# Flask 服务端口
FLASK_PORT = 5000
