"""
销量预测算法模块

集成三种预测模型，取加权平均作为最终预测结果：
1. 线性回归 (Linear Regression) — 捕捉线性趋势
2. 随机森林回归 (Random Forest) — 捕捉非线性模式
3. 指数平滑 (Exponential Smoothing) — 捕捉时序惯性

最终预测 = w1*线性回归 + w2*随机森林 + w3*指数平滑
权重通过各模型在验证集上的表现动态分配
"""

import numpy as np
import pandas as pd
from sklearn.linear_model import LinearRegression
from sklearn.ensemble import RandomForestRegressor
from sklearn.preprocessing import StandardScaler
from sklearn.metrics import mean_squared_error


def build_features(sales_series: np.ndarray) -> tuple:
    """
    构建时间序列特征矩阵

    特征工程：
    - day_index: 天序号 (0,1,2,...) — 线性趋势
    - lag_1: 前1天销量 — 短期惯性
    - lag_3: 前3天销量 — 中期趋势
    - lag_7: 前7天销量 — 周期性
    - rolling_mean_3: 3天滑动平均 — 平滑趋势
    - rolling_mean_7: 7天滑动平均 — 长期趋势
    - rolling_std_3: 3天滑动标准差 — 波动性

    Returns:
        (X, y) 特征矩阵和目标值
    """
    n = len(sales_series)
    if n < 8:
        # 数据不足，仅用天序号
        X = np.arange(n).reshape(-1, 1)
        return X, sales_series

    df = pd.DataFrame({'sales': sales_series})
    df['day_index'] = np.arange(n)
    df['lag_1'] = df['sales'].shift(1)
    df['lag_3'] = df['sales'].shift(3)
    df['lag_7'] = df['sales'].shift(7)
    df['rolling_mean_3'] = df['sales'].rolling(3).mean()
    df['rolling_mean_7'] = df['sales'].rolling(7).mean()
    df['rolling_std_3'] = df['sales'].rolling(3).std()

    # 去掉 NaN 行（前7行）
    df = df.dropna().reset_index(drop=True)

    feature_cols = ['day_index', 'lag_1', 'lag_3', 'lag_7',
                    'rolling_mean_3', 'rolling_mean_7', 'rolling_std_3']
    X = df[feature_cols].values
    y = df['sales'].values
    return X, y


def exponential_smoothing(series: np.ndarray, alpha: float = 0.3) -> np.ndarray:
    """
    简单指数平滑 (Simple Exponential Smoothing)
    S_t = alpha * X_t + (1 - alpha) * S_{t-1}

    Args:
        series: 时间序列数据
        alpha: 平滑系数 (0-1), 越大越重视近期数据
    Returns:
        平滑后的序列
    """
    result = np.zeros(len(series))
    result[0] = series[0]
    for i in range(1, len(series)):
        result[i] = alpha * series[i] + (1 - alpha) * result[i - 1]
    return result


def forecast_exponential_smoothing(series: np.ndarray, forecast_days: int,
                                   alpha: float = 0.3) -> np.ndarray:
    """
    指数平滑预测：用最后的平滑值 + 趋势分量外推

    加入双指数平滑 (Holt's method):
    - Level:  L_t = alpha * X_t + (1-alpha) * (L_{t-1} + T_{t-1})
    - Trend:  T_t = beta * (L_t - L_{t-1}) + (1-beta) * T_{t-1}
    - 预测:   F_{t+k} = L_t + k * T_t
    """
    beta = 0.1  # 趋势平滑系数
    n = len(series)
    if n < 2:
        return np.full(forecast_days, series[-1] if n > 0 else 0)

    # 初始化
    level = float(series[0])
    trend = float(series[1] - series[0])

    for i in range(1, n):
        new_level = alpha * series[i] + (1 - alpha) * (level + trend)
        new_trend = beta * (new_level - level) + (1 - beta) * trend
        level = new_level
        trend = new_trend

    # 外推预测
    predictions = np.array([level + (k + 1) * trend for k in range(forecast_days)])
    return np.maximum(predictions, 0)  # 销量不能为负


def forecast_linear_regression(X: np.ndarray, y: np.ndarray,
                               forecast_days: int) -> tuple:
    """
    线性回归预测

    使用 sklearn LinearRegression:
    y = w0 + w1*day_index + w2*lag_1 + ... + w7*rolling_std_3

    Returns:
        (predictions, model_score)
    """
    if len(X) < 3:
        return np.full(forecast_days, np.mean(y) if len(y) > 0 else 0), 0.0

    scaler = StandardScaler()
    X_scaled = scaler.fit_transform(X)

    model = LinearRegression()
    model.fit(X_scaled, y)
    train_score = max(0, model.score(X_scaled, y))

    # 构建未来特征（用最后一行的值作为基础）
    last_row = X[-1].copy()
    predictions = []
    recent_preds = list(y[-7:])  # 最近7个值用于构建 lag 特征

    for k in range(forecast_days):
        # 更新特征
        future_row = last_row.copy()
        future_row[0] = X[-1, 0] + k + 1  # day_index 递增

        if len(recent_preds) >= 1:
            future_row[1] = recent_preds[-1]  # lag_1
        if len(recent_preds) >= 3:
            future_row[2] = recent_preds[-3]  # lag_3
        if len(recent_preds) >= 7:
            future_row[3] = recent_preds[-7]  # lag_7

        # rolling features
        if len(recent_preds) >= 3:
            future_row[4] = np.mean(recent_preds[-3:])  # rolling_mean_3
        if len(recent_preds) >= 7:
            future_row[5] = np.mean(recent_preds[-7:])  # rolling_mean_7
            future_row[6] = np.std(recent_preds[-3:])   # rolling_std_3

        pred = model.predict(scaler.transform(future_row.reshape(1, -1)))[0]
        pred = max(0, pred)
        predictions.append(pred)
        recent_preds.append(pred)

    return np.array(predictions), train_score


def forecast_random_forest(X: np.ndarray, y: np.ndarray,
                           forecast_days: int) -> tuple:
    """
    随机森林回归预测

    使用 sklearn RandomForestRegressor:
    - n_estimators=100 棵决策树
    - 能捕捉非线性模式和特征交互
    - 对异常值鲁棒

    Returns:
        (predictions, model_score)
    """
    if len(X) < 5:
        return np.full(forecast_days, np.mean(y) if len(y) > 0 else 0), 0.0

    scaler = StandardScaler()
    X_scaled = scaler.fit_transform(X)

    model = RandomForestRegressor(
        n_estimators=100,
        max_depth=5,
        min_samples_split=2,
        random_state=42
    )
    model.fit(X_scaled, y)
    train_score = max(0, model.score(X_scaled, y))

    # 构建未来特征
    last_row = X[-1].copy()
    predictions = []
    recent_preds = list(y[-7:])

    for k in range(forecast_days):
        future_row = last_row.copy()
        future_row[0] = X[-1, 0] + k + 1

        if len(recent_preds) >= 1:
            future_row[1] = recent_preds[-1]
        if len(recent_preds) >= 3:
            future_row[2] = recent_preds[-3]
        if len(recent_preds) >= 7:
            future_row[3] = recent_preds[-7]
        if len(recent_preds) >= 3:
            future_row[4] = np.mean(recent_preds[-3:])
        if len(recent_preds) >= 7:
            future_row[5] = np.mean(recent_preds[-7:])
            future_row[6] = np.std(recent_preds[-3:])

        pred = model.predict(scaler.transform(future_row.reshape(1, -1)))[0]
        pred = max(0, pred)
        predictions.append(pred)
        recent_preds.append(pred)

    return np.array(predictions), train_score


def ensemble_forecast(sales_data: np.ndarray, forecast_days: int = 7) -> dict:
    """
    集成预测 — 三种模型加权融合

    步骤:
    1. 分别运行线性回归、随机森林、指数平滑三个模型
    2. 根据各模型在训练集上的 R² 分数分配权重
    3. 加权平均得到最终预测

    Args:
        sales_data: 历史每日销量数组
        forecast_days: 预测天数

    Returns:
        dict with keys:
        - forecast: 最终预测值列表
        - models: 各模型详细结果
        - confidence: 预测置信度
    """
    if len(sales_data) == 0:
        return {
            'forecast': [0] * forecast_days,
            'models': {},
            'confidence': 0.0
        }

    sales = np.array(sales_data, dtype=float)

    # 1. 指数平滑预测
    es_pred = forecast_exponential_smoothing(sales, forecast_days)
    es_score = 0.5  # 指数平滑没有 R²，给基础分

    # 2. 线性回归 + 随机森林（需要特征工程）
    X, y = build_features(sales)

    if X.shape[1] > 1:  # 特征充足
        lr_pred, lr_score = forecast_linear_regression(X, y, forecast_days)
        rf_pred, rf_score = forecast_random_forest(X, y, forecast_days)
    else:
        # 数据太少，仅用简单线性回归
        lr_model = LinearRegression()
        lr_model.fit(X, y)
        lr_score = max(0, lr_model.score(X, y))
        future_X = np.arange(len(sales), len(sales) + forecast_days).reshape(-1, 1)
        lr_pred = np.maximum(lr_model.predict(future_X), 0)
        rf_pred = es_pred.copy()
        rf_score = 0.0

    # 3. 动态权重分配（基于模型得分）
    total_score = lr_score + rf_score + es_score
    if total_score == 0:
        w_lr, w_rf, w_es = 1/3, 1/3, 1/3
    else:
        w_lr = lr_score / total_score
        w_rf = rf_score / total_score
        w_es = es_score / total_score

    # 4. 加权集成
    ensemble = w_lr * lr_pred + w_rf * rf_pred + w_es * es_pred
    ensemble = np.maximum(ensemble, 0).astype(int).tolist()

    # 5. 置信度评估
    cv = np.std(sales) / np.mean(sales) if np.mean(sales) > 0 else 1.0
    confidence = round(max(0.2, min(0.95, 1.0 - cv)), 2)

    return {
        'forecast': ensemble,
        'total_forecast': sum(ensemble),
        'models': {
            'linear_regression': {
                'predictions': np.maximum(lr_pred, 0).astype(int).tolist(),
                'score': round(lr_score, 4),
                'weight': round(w_lr, 4)
            },
            'random_forest': {
                'predictions': np.maximum(rf_pred, 0).astype(int).tolist(),
                'score': round(rf_score, 4),
                'weight': round(w_rf, 4)
            },
            'exponential_smoothing': {
                'predictions': np.maximum(es_pred, 0).astype(int).tolist(),
                'score': round(es_score, 4),
                'weight': round(w_es, 4)
            }
        },
        'confidence': confidence
    }
