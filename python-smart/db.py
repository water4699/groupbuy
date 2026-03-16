"""
数据库访问层
从 MySQL 读取订单、商品、用户等数据供算法使用
"""

import pymysql
import pandas as pd
from config import DB_CONFIG


def get_connection():
    """获取数据库连接"""
    return pymysql.connect(**DB_CONFIG)


def get_product_daily_sales(product_id: int, days: int = 30) -> pd.DataFrame:
    """
    获取商品近N天的每日销量
    通过 t_order + t_order_item JOIN 统计

    Returns:
        DataFrame with columns: [date, quantity]
    """
    conn = get_connection()
    try:
        sql = """
            SELECT
                DATE(o.create_time) AS sale_date,
                SUM(oi.quantity) AS quantity
            FROM t_order o
            JOIN t_order_item oi ON o.id = oi.order_id
            WHERE oi.product_id = %s
              AND o.status IN (1, 2, 3)
              AND o.deleted = 0
              AND o.create_time >= DATE_SUB(CURDATE(), INTERVAL %s DAY)
            GROUP BY DATE(o.create_time)
            ORDER BY sale_date
        """
        df = pd.read_sql(sql, conn, params=[product_id, days])
        # 补全缺失日期（没有销量的天补0）
        if not df.empty:
            date_range = pd.date_range(
                end=pd.Timestamp.now().normalize(),
                periods=days, freq='D'
            )
            full_df = pd.DataFrame({'sale_date': date_range})
            full_df['sale_date'] = full_df['sale_date'].dt.date
            df['sale_date'] = pd.to_datetime(df['sale_date']).dt.date
            df = full_df.merge(df, on='sale_date', how='left').fillna(0)
            df['quantity'] = df['quantity'].astype(int)
        return df
    finally:
        conn.close()


def get_all_products() -> pd.DataFrame:
    """获取所有上架商品"""
    conn = get_connection()
    try:
        sql = """
            SELECT id, name, main_image, group_price, stock, sales
            FROM t_product
            WHERE status = 1 AND deleted = 0
        """
        return pd.read_sql(sql, conn)
    finally:
        conn.close()


def get_hot_products(limit: int = 10) -> pd.DataFrame:
    """获取热销商品"""
    conn = get_connection()
    try:
        sql = """
            SELECT id, name, main_image, group_price, stock, sales
            FROM t_product
            WHERE status = 1 AND deleted = 0
            ORDER BY sales DESC
            LIMIT %s
        """
        return pd.read_sql(sql, conn, params=[limit])
    finally:
        conn.close()


def get_user_item_matrix() -> pd.DataFrame:
    """
    构建 用户-商品 购买矩阵
    行=用户ID, 列=商品ID, 值=购买次数

    Returns:
        DataFrame (user_id × product_id) 矩阵
    """
    conn = get_connection()
    try:
        sql = """
            SELECT
                o.user_id,
                oi.product_id,
                SUM(oi.quantity) AS buy_count
            FROM t_order o
            JOIN t_order_item oi ON o.id = oi.order_id
            WHERE o.status IN (1, 2, 3)
              AND o.deleted = 0
            GROUP BY o.user_id, oi.product_id
        """
        df = pd.read_sql(sql, conn)
        if df.empty:
            return pd.DataFrame()
        # 构建 pivot 矩阵
        matrix = df.pivot_table(
            index='user_id', columns='product_id',
            values='buy_count', fill_value=0
        )
        return matrix
    finally:
        conn.close()


def get_user_purchase_stats() -> pd.DataFrame:
    """
    获取用户购买行为特征（用于聚类分析）
    特征: 总订单数, 总消费金额, 平均订单金额, 购买商品种类数, 注册天数
    """
    conn = get_connection()
    try:
        sql = """
            SELECT
                u.id AS user_id,
                COUNT(DISTINCT o.id) AS order_count,
                COALESCE(SUM(o.pay_amount), 0) AS total_spent,
                COALESCE(AVG(o.pay_amount), 0) AS avg_order_amount,
                COUNT(DISTINCT oi.product_id) AS product_variety,
                DATEDIFF(NOW(), u.create_time) AS days_since_register
            FROM t_user u
            LEFT JOIN t_order o ON u.id = o.user_id AND o.status IN (1,2,3) AND o.deleted = 0
            LEFT JOIN t_order_item oi ON o.id = oi.order_id
            WHERE u.deleted = 0 AND u.status = 1
            GROUP BY u.id, u.create_time
        """
        return pd.read_sql(sql, conn)
    finally:
        conn.close()
