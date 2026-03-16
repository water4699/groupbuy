"""
社区团购智能算法微服务

Flask REST API，为 Java Spring Boot 后端提供智能算法能力：
  - /api/forecast    — 销量预测 (线性回归 + 随机森林 + 指数平滑 集成)
  - /api/recommend   — 智能推荐 (User-CF + Item-CF 混合协同过滤)
  - /api/cluster     — 用户聚类 (K-Means + 轮廓系数自动选K)
  - /api/restock     — 库存补货建议 (基于预测结果)

启动: python app.py
访问: http://localhost:5000
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import traceback

from config import FLASK_PORT
import db
from algorithms.forecast import ensemble_forecast
from algorithms.recommend import hybrid_recommend
from algorithms.cluster import cluster_users

app = Flask(__name__)
CORS(app)


@app.route('/api/forecast', methods=['GET'])
def forecast():
    """
    销量预测接口

    参数:
        product_id (int, optional): 商品ID，为空则预测所有热销商品
        days (int, optional): 预测天数，默认7

    返回: 各商品的预测结果，包含三个模型的预测值和集成预测
    """
    try:
        product_id = request.args.get('product_id', type=int)
        days = request.args.get('days', 7, type=int)

        if product_id:
            # 单个商品预测
            sales_df = db.get_product_daily_sales(product_id, days=30)
            sales_data = sales_df['quantity'].tolist() if not sales_df.empty else []
            result = ensemble_forecast(sales_data, days)

            # 补充商品信息
            products = db.get_all_products()
            product_info = products[products['id'] == product_id]
            if not product_info.empty:
                p = product_info.iloc[0]
                result['product_id'] = product_id
                result['product_name'] = p['name']
                result['current_stock'] = int(p['stock']) if p['stock'] else 0
                result['suggest_restock'] = max(0, result['total_forecast'] - result['current_stock'])
                result['history_sales'] = sales_data[-7:] if len(sales_data) >= 7 else sales_data

            return jsonify({'code': 200, 'data': [result]})
        else:
            # 预测热销商品
            hot_products = db.get_hot_products(10)
            results = []
            for _, p in hot_products.iterrows():
                sales_df = db.get_product_daily_sales(int(p['id']), days=30)
                sales_data = sales_df['quantity'].tolist() if not sales_df.empty else []
                result = ensemble_forecast(sales_data, days)
                result['product_id'] = int(p['id'])
                result['product_name'] = p['name']
                result['current_stock'] = int(p['stock']) if p['stock'] else 0
                result['suggest_restock'] = max(0, result['total_forecast'] - result['current_stock'])
                result['history_sales'] = sales_data[-7:] if len(sales_data) >= 7 else sales_data
                results.append(result)

            return jsonify({'code': 200, 'data': results})

    except Exception as e:
        traceback.print_exc()
        return jsonify({'code': 500, 'message': str(e)}), 500


@app.route('/api/recommend', methods=['GET'])
def recommend():
    """
    智能推荐接口

    参数:
        user_id (int, optional): 用户ID，为空则返回全局热门
        limit (int, optional): 推荐数量，默认10

    返回: 推荐商品列表，包含推荐分数和推荐理由
    """
    try:
        user_id = request.args.get('user_id', type=int)
        limit = request.args.get('limit', 10, type=int)

        # 获取用户-商品矩阵
        matrix = db.get_user_item_matrix()

        if user_id and not matrix.empty and user_id in matrix.index:
            # 个性化推荐: 混合协同过滤
            results = hybrid_recommend(matrix, user_id, limit)
        else:
            # 全局热门推荐
            results = []

        # 补充商品详细信息
        if results:
            all_products = db.get_all_products()
            for r in results:
                pid = r['product_id']
                p = all_products[all_products['id'] == pid]
                if not p.empty:
                    r['product_name'] = p.iloc[0]['name']
                    r['product_image'] = p.iloc[0]['main_image']
                    r['group_price'] = float(p.iloc[0]['group_price']) if p.iloc[0]['group_price'] else 0
                    r['sales'] = int(p.iloc[0]['sales']) if p.iloc[0]['sales'] else 0

        # 如果推荐不足，用热门商品补充
        if len(results) < limit:
            hot_products = db.get_hot_products(limit)
            existing_ids = {r['product_id'] for r in results}
            for _, p in hot_products.iterrows():
                if int(p['id']) not in existing_ids and len(results) < limit:
                    results.append({
                        'product_id': int(p['id']),
                        'product_name': p['name'],
                        'product_image': p['main_image'],
                        'group_price': float(p['group_price']) if p['group_price'] else 0,
                        'sales': int(p['sales']) if p['sales'] else 0,
                        'score': round(50.0 * (1 - len(results) / limit), 1),
                        'reason': '热销商品，大家都在买',
                        'algorithm': '热度排序 (全局热门)'
                    })

        return jsonify({'code': 200, 'data': results})

    except Exception as e:
        traceback.print_exc()
        return jsonify({'code': 500, 'message': str(e)}), 500


@app.route('/api/cluster', methods=['GET'])
def cluster():
    """
    用户聚类分析接口

    参数:
        n_clusters (int, optional): 聚类数，为空则自动确定最佳K

    返回: 聚类结果，包含群体画像、用户归属、轮廓系数
    """
    try:
        n_clusters = request.args.get('n_clusters', type=int)

        # 获取用户购买行为数据
        user_stats = db.get_user_purchase_stats()

        if user_stats.empty:
            return jsonify({
                'code': 200,
                'data': {
                    'n_clusters': 0,
                    'clusters': [],
                    'users': [],
                    'message': '暂无足够的用户数据进行聚类分析'
                }
            })

        result = cluster_users(user_stats, n_clusters)
        return jsonify({'code': 200, 'data': result})

    except Exception as e:
        traceback.print_exc()
        return jsonify({'code': 500, 'message': str(e)}), 500


@app.route('/api/restock', methods=['GET'])
def restock():
    """
    库存补货建议接口

    参数:
        safety_days (int, optional): 安全库存天数，默认3

    返回: 需要补货的商品列表（按紧急度排序）
    """
    try:
        safety_days = request.args.get('safety_days', 3, type=int)

        all_products = db.get_all_products()
        suggestions = []

        for _, p in all_products.iterrows():
            sales_df = db.get_product_daily_sales(int(p['id']), days=30)
            sales_data = sales_df['quantity'].tolist() if not sales_df.empty else []
            result = ensemble_forecast(sales_data, safety_days)

            current_stock = int(p['stock']) if p['stock'] else 0
            suggest_restock = max(0, result['total_forecast'] - current_stock)

            if suggest_restock > 0:
                urgency = suggest_restock / current_stock if current_stock > 0 else 999
                suggestions.append({
                    'product_id': int(p['id']),
                    'product_name': p['name'],
                    'current_stock': current_stock,
                    'forecast_sales': result['total_forecast'],
                    'suggest_restock': suggest_restock,
                    'urgency': round(urgency, 2),
                    'confidence': result['confidence'],
                    'forecast_detail': result['forecast']
                })

        # 按紧急度降序
        suggestions.sort(key=lambda x: -x['urgency'])

        return jsonify({'code': 200, 'data': suggestions})

    except Exception as e:
        traceback.print_exc()
        return jsonify({'code': 500, 'message': str(e)}), 500


@app.route('/health', methods=['GET'])
def health():
    """健康检查"""
    return jsonify({
        'status': 'UP',
        'service': '社区团购智能算法微服务',
        'algorithms': [
            '线性回归 (sklearn.linear_model.LinearRegression)',
            '随机森林 (sklearn.ensemble.RandomForestRegressor)',
            '指数平滑 (Holt双指数平滑)',
            '协同过滤 (sklearn.metrics.pairwise.cosine_similarity)',
            'K-Means聚类 (sklearn.cluster.KMeans)',
            '轮廓系数 (sklearn.metrics.silhouette_score)'
        ]
    })


if __name__ == '__main__':
    print('=' * 50)
    print('  社区团购智能算法微服务启动成功！')
    print(f'  访问地址: http://localhost:{FLASK_PORT}')
    print('  健康检查: http://localhost:{}/health'.format(FLASK_PORT))
    print('  API列表:')
    print('    GET /api/forecast   - 销量预测')
    print('    GET /api/recommend  - 智能推荐')
    print('    GET /api/cluster    - 用户聚类')
    print('    GET /api/restock    - 库存补货建议')
    print('=' * 50)
    app.run(host='0.0.0.0', port=FLASK_PORT, debug=True)
