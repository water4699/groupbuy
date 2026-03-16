"""
智能推荐算法模块

基于 scikit-learn 的协同过滤推荐：
1. User-based CF: 余弦相似度 (cosine_similarity) 找相似用户
2. Item-based CF: 商品共现矩阵，找相似商品
3. 冷启动兜底: 全局热门 + 时间衰减

核心依赖: sklearn.metrics.pairwise.cosine_similarity
"""

import numpy as np
import pandas as pd
from sklearn.metrics.pairwise import cosine_similarity
from sklearn.preprocessing import normalize


def user_based_recommend(user_item_matrix: pd.DataFrame,
                         target_user_id: int,
                         top_n: int = 10,
                         k_neighbors: int = 5) -> list:
    """
    基于用户的协同过滤推荐 (User-based Collaborative Filtering)

    算法步骤:
    1. 构建 用户-商品 购买矩阵 M (m×n)
    2. 用 cosine_similarity 计算用户间相似度矩阵 S (m×m)
    3. 找到目标用户的 Top-K 相似用户
    4. 聚合相似用户购买过但目标用户未购买的商品
    5. 按加权分数排序，返回 Top-N 推荐

    公式:
        similarity(u, v) = cos(u, v) = (u · v) / (||u|| × ||v||)
        score(u, item) = Σ [sim(u, vi) × rating(vi, item)] / Σ |sim(u, vi)|

    Args:
        user_item_matrix: 用户-商品购买矩阵 (DataFrame, index=user_id, columns=product_id)
        target_user_id: 目标用户ID
        top_n: 推荐商品数量
        k_neighbors: 相似用户数量

    Returns:
        推荐商品列表 [{product_id, score, reason}]
    """
    if user_item_matrix.empty or target_user_id not in user_item_matrix.index:
        return []

    # 1. 计算用户间余弦相似度矩阵
    similarity_matrix = cosine_similarity(user_item_matrix)
    sim_df = pd.DataFrame(
        similarity_matrix,
        index=user_item_matrix.index,
        columns=user_item_matrix.index
    )

    # 2. 找到 Top-K 相似用户（排除自身）
    user_similarities = sim_df[target_user_id].drop(target_user_id)
    top_k_users = user_similarities.nlargest(k_neighbors)

    # 3. 目标用户已购买的商品
    user_purchased = set(
        user_item_matrix.columns[user_item_matrix.loc[target_user_id] > 0]
    )

    # 4. 计算推荐分数
    #    score(item) = Σ [sim(target, neighbor) × neighbor购买量] / Σ |sim|
    candidate_scores = {}
    total_sim = top_k_users.abs().sum()
    if total_sim == 0:
        return []

    for neighbor_id, sim_score in top_k_users.items():
        if sim_score <= 0:
            continue
        neighbor_purchases = user_item_matrix.loc[neighbor_id]
        for product_id in neighbor_purchases.index:
            if product_id in user_purchased:
                continue  # 跳过已购买的
            if neighbor_purchases[product_id] > 0:
                weighted_score = sim_score * neighbor_purchases[product_id]
                if product_id not in candidate_scores:
                    candidate_scores[product_id] = 0.0
                candidate_scores[product_id] += weighted_score

    # 5. 归一化到 0-100 并排序
    if not candidate_scores:
        return []

    max_score = max(candidate_scores.values())
    results = []
    for pid, score in sorted(candidate_scores.items(), key=lambda x: -x[1])[:top_n]:
        normalized_score = round(score / max_score * 100, 1) if max_score > 0 else 0
        results.append({
            'product_id': int(pid),
            'score': normalized_score,
            'reason': '与你购买习惯相似的用户也在买',
            'algorithm': 'User-based CF (余弦相似度)'
        })

    return results


def item_based_recommend(user_item_matrix: pd.DataFrame,
                         target_user_id: int,
                         top_n: int = 10) -> list:
    """
    基于商品的协同过滤推荐 (Item-based Collaborative Filtering)

    算法步骤:
    1. 对 用户-商品 矩阵转置，得到 商品-用户 矩阵
    2. 用 cosine_similarity 计算商品间相似度
    3. 对目标用户购买过的每个商品，找其相似商品
    4. 聚合分数，排除已购买的，返回 Top-N

    公式:
        similarity(i, j) = cos(i, j) = (i · j) / (||i|| × ||j||)
        score(u, item_j) = Σ [sim(item_i, item_j) × purchased(u, item_i)]

    Returns:
        推荐商品列表 [{product_id, score, reason}]
    """
    if user_item_matrix.empty or target_user_id not in user_item_matrix.index:
        return []

    # 1. 转置矩阵: 行=商品, 列=用户
    item_user_matrix = user_item_matrix.T

    # 2. 计算商品间余弦相似度
    item_similarity = cosine_similarity(item_user_matrix)
    item_sim_df = pd.DataFrame(
        item_similarity,
        index=item_user_matrix.index,
        columns=item_user_matrix.index
    )

    # 3. 目标用户已购买的商品及购买量
    user_row = user_item_matrix.loc[target_user_id]
    purchased_items = user_row[user_row > 0]

    # 4. 计算推荐分数
    candidate_scores = {}
    for item_id, buy_count in purchased_items.items():
        similar_items = item_sim_df[item_id]
        for other_item, sim_score in similar_items.items():
            if other_item == item_id or other_item in purchased_items.index:
                continue  # 跳过自身和已购买的
            if sim_score <= 0:
                continue
            if other_item not in candidate_scores:
                candidate_scores[other_item] = 0.0
            candidate_scores[other_item] += sim_score * buy_count

    # 5. 归一化并排序
    if not candidate_scores:
        return []

    max_score = max(candidate_scores.values())
    results = []
    for pid, score in sorted(candidate_scores.items(), key=lambda x: -x[1])[:top_n]:
        normalized_score = round(score / max_score * 100, 1) if max_score > 0 else 0
        results.append({
            'product_id': int(pid),
            'score': normalized_score,
            'reason': '买过相似商品的人也在买这个',
            'algorithm': 'Item-based CF (余弦相似度)'
        })

    return results


def hybrid_recommend(user_item_matrix: pd.DataFrame,
                     target_user_id: int,
                     top_n: int = 10) -> list:
    """
    混合推荐 — 融合 User-based 和 Item-based 两种协同过滤

    融合策略:
    - User-based 权重 0.6 (社区团购场景下用户群体行为更重要)
    - Item-based 权重 0.4
    - 对两种结果合并去重，加权求和后排序

    冷启动:
    - 新用户或数据不足时，返回空列表（交给 Java 端用全局热门兜底）
    """
    if user_item_matrix.empty:
        return []

    user_results = user_based_recommend(user_item_matrix, target_user_id, top_n * 2)
    item_results = item_based_recommend(user_item_matrix, target_user_id, top_n * 2)

    # 融合两种结果
    combined = {}
    for r in user_results:
        pid = r['product_id']
        combined[pid] = {
            'product_id': pid,
            'score': r['score'] * 0.6,
            'reason': r['reason'],
            'algorithm': '混合推荐 (User-CF 60% + Item-CF 40%)'
        }

    for r in item_results:
        pid = r['product_id']
        if pid in combined:
            combined[pid]['score'] += r['score'] * 0.4
        else:
            combined[pid] = {
                'product_id': pid,
                'score': r['score'] * 0.4,
                'reason': r['reason'],
                'algorithm': '混合推荐 (User-CF 60% + Item-CF 40%)'
            }

    # 归一化到 0-100
    results = sorted(combined.values(), key=lambda x: -x['score'])[:top_n]
    if results:
        max_score = results[0]['score']
        if max_score > 0:
            for r in results:
                r['score'] = round(r['score'] / max_score * 100, 1)

    return results
