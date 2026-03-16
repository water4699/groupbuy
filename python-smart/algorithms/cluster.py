"""
用户聚类分析模块

使用 K-Means 算法对用户进行分群：
- 基于用户购买行为特征进行聚类
- 自动确定最佳聚类数 K (轮廓系数法)
- 为每个群体生成标签和运营建议

核心依赖: sklearn.cluster.KMeans, sklearn.metrics.silhouette_score
"""

import numpy as np
import pandas as pd
from sklearn.cluster import KMeans
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import silhouette_score


def find_optimal_k(X_scaled: np.ndarray, max_k: int = 6) -> int:
    """
    使用轮廓系数 (Silhouette Score) 自动确定最佳聚类数 K

    轮廓系数 = (b - a) / max(a, b)
    - a: 样本到同簇其他样本的平均距离 (凝聚度)
    - b: 样本到最近其他簇的平均距离 (分离度)
    - 取值 [-1, 1], 越大越好

    Args:
        X_scaled: 标准化后的特征矩阵
        max_k: 最大尝试的 K 值

    Returns:
        最佳 K 值
    """
    n_samples = len(X_scaled)
    if n_samples < 4:
        return 2

    max_k = min(max_k, n_samples - 1)
    best_k = 2
    best_score = -1

    for k in range(2, max_k + 1):
        kmeans = KMeans(n_clusters=k, random_state=42, n_init=10)
        labels = kmeans.fit_predict(X_scaled)
        score = silhouette_score(X_scaled, labels)
        if score > best_score:
            best_score = score
            best_k = k

    return best_k


def generate_cluster_label(center: np.ndarray, feature_names: list) -> dict:
    """
    根据聚类中心特征值生成群体标签和运营建议

    根据消费金额和频次的高低组合判断用户类型:
    - 高频高额 → 忠实高价值用户
    - 高频低额 → 活跃价格敏感用户
    - 低频高额 → 潜力大单用户
    - 低频低额 → 沉默用户

    Args:
        center: 聚类中心向量 (标准化后的值)
        feature_names: 特征名称列表
    """
    # 获取各维度标准化后的值
    feature_dict = dict(zip(feature_names, center))

    order_count = feature_dict.get('order_count', 0)
    total_spent = feature_dict.get('total_spent', 0)
    avg_order = feature_dict.get('avg_order_amount', 0)
    variety = feature_dict.get('product_variety', 0)

    # 判断用户类型
    if order_count > 0.5 and total_spent > 0.5:
        label = '忠实高价值用户'
        suggestion = '维护关系，提供专属优惠和优先配送'
        color = '#FF6B6B'
    elif order_count > 0.5 and total_spent <= 0.5:
        label = '活跃价格敏感用户'
        suggestion = '推送限时特价活动，提高客单价'
        color = '#4ECDC4'
    elif order_count <= 0.5 and total_spent > 0:
        label = '潜力大单用户'
        suggestion = '增加触达频次，推荐高性价比商品组合'
        color = '#45B7D1'
    elif variety > 0.5:
        label = '探索型用户'
        suggestion = '推荐新品和跨品类商品，保持新鲜感'
        color = '#96CEB4'
    else:
        label = '沉默用户'
        suggestion = '发送唤醒优惠券，新用户引导活动'
        color = '#999999'

    return {
        'label': label,
        'suggestion': suggestion,
        'color': color
    }


def cluster_users(user_stats: pd.DataFrame, n_clusters: int = None) -> dict:
    """
    K-Means 用户聚类分析

    算法步骤:
    1. 特征标准化 (StandardScaler): 消除量纲差异
    2. 自动确定最佳 K (轮廓系数法)
    3. K-Means 聚类 (scikit-learn)
    4. 为每个群体生成标签和运营建议
    5. 返回每个用户的群体归属和群体画像

    特征维度:
    - order_count: 总订单数
    - total_spent: 总消费金额
    - avg_order_amount: 平均订单金额
    - product_variety: 购买商品种类数
    - days_since_register: 注册天数

    Args:
        user_stats: 用户购买行为特征 DataFrame
        n_clusters: 聚类数（None则自动确定）

    Returns:
        {
            'n_clusters': 最终聚类数,
            'silhouette_score': 轮廓系数,
            'clusters': [{label, count, percentage, suggestion, center, color}],
            'users': [{user_id, cluster_id, cluster_label}]
        }
    """
    if user_stats.empty or len(user_stats) < 4:
        return {
            'n_clusters': 0,
            'silhouette_score': 0,
            'clusters': [],
            'users': [],
            'message': '用户数据不足，无法进行聚类分析'
        }

    feature_cols = ['order_count', 'total_spent', 'avg_order_amount',
                    'product_variety', 'days_since_register']
    X = user_stats[feature_cols].values

    # 1. 特征标准化
    scaler = StandardScaler()
    X_scaled = scaler.fit_transform(X)

    # 2. 确定最佳 K
    if n_clusters is None:
        n_clusters = find_optimal_k(X_scaled)

    # 3. K-Means 聚类
    kmeans = KMeans(n_clusters=n_clusters, random_state=42, n_init=10)
    labels = kmeans.fit_predict(X_scaled)

    # 4. 评估轮廓系数
    sil_score = round(silhouette_score(X_scaled, labels), 4) if n_clusters > 1 else 0

    # 5. 构建群体画像
    user_stats = user_stats.copy()
    user_stats['cluster_id'] = labels
    total_users = len(user_stats)

    clusters = []
    for i in range(n_clusters):
        cluster_mask = labels == i
        cluster_size = int(cluster_mask.sum())
        center = kmeans.cluster_centers_[i]

        # 生成标签和建议
        label_info = generate_cluster_label(center, feature_cols)

        # 还原聚类中心到原始尺度
        original_center = scaler.inverse_transform(center.reshape(1, -1))[0]
        center_dict = {
            feature_cols[j]: round(float(original_center[j]), 2)
            for j in range(len(feature_cols))
        }

        clusters.append({
            'cluster_id': i,
            'label': label_info['label'],
            'count': cluster_size,
            'percentage': round(cluster_size / total_users * 100, 1),
            'suggestion': label_info['suggestion'],
            'color': label_info['color'],
            'center': center_dict
        })

    # 6. 用户归属
    users = []
    for _, row in user_stats.iterrows():
        cluster_id = int(row['cluster_id'])
        users.append({
            'user_id': int(row['user_id']),
            'cluster_id': cluster_id,
            'cluster_label': clusters[cluster_id]['label']
        })

    return {
        'n_clusters': n_clusters,
        'silhouette_score': sil_score,
        'algorithm': 'K-Means (scikit-learn)',
        'feature_scaling': 'StandardScaler',
        'optimal_k_method': '轮廓系数法 (Silhouette Score)',
        'clusters': clusters,
        'users': users
    }
