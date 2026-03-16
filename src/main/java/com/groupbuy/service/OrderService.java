package com.groupbuy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.groupbuy.dto.request.OrderRequest;
import com.groupbuy.dto.response.OrderDetailResponse;
import com.groupbuy.dto.response.OrderResponse;
import com.groupbuy.entity.Order;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     * @param request 订单请求（含活动ID、商品列表、收货信息）
     * @return 创建成功的订单信息
     */
    OrderResponse createOrder(OrderRequest request);

    /**
     * 获取订单详情
     * @param id 订单ID
     * @return 订单详情（含订单明细）
     */
    OrderDetailResponse getOrderDetail(Long id);

    /**
     * 根据订单编号获取订单详情
     * @param orderNo 订单编号
     * @return 订单详情
     */
    OrderDetailResponse getOrderByOrderNo(String orderNo);

    /**
     * 分页查询用户订单
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 分页订单列表
     */
    IPage<OrderResponse> listUserOrders(Integer pageNum, Integer pageSize, Long userId, Integer status);

    /**
     * 分页查询团长订单
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param leaderId 团长ID
     * @param status 订单状态（可选）
     * @return 分页订单列表
     */
    IPage<OrderResponse> listLeaderOrders(Integer pageNum, Integer pageSize, Long leaderId, Integer status);

    /**
     * 分页查询所有订单（管理员）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param status 订单状态（可选）
     * @param keyword 关键词（可选）
     * @return 分页订单列表
     */
    IPage<OrderResponse> listAllOrders(Integer pageNum, Integer pageSize, Integer status, String keyword);

    /**
     * 支付订单（模拟支付）
     * @param orderId 订单ID
     * @return 是否支付成功
     */
    boolean payOrder(Long orderId);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @return 是否取消成功
     */
    boolean cancelOrder(Long orderId);

    /**
     * 订单发货/开始配送（团长操作）
     * @param orderId 订单ID
     * @return 是否操作成功
     */
    boolean deliverOrder(Long orderId);

    /**
     * 确认收货（用户操作）
     * @param orderId 订单ID
     * @return 是否操作成功
     */
    boolean confirmReceive(Long orderId);

    /**
     * 申请退款
     * @param orderId 订单ID
     * @param reason 退款原因
     * @return 是否申请成功
     */
    boolean applyRefund(Long orderId, String reason);

    /**
     * 处理退款（管理员/团长）
     * @param orderId 订单ID
     * @param approved 是否同意
     * @return 是否处理成功
     */
    boolean processRefund(Long orderId, boolean approved);

    /**
     * 获取活动的订单列表
     * @param activityId 活动ID
     * @return 订单列表
     */
    List<OrderResponse> getActivityOrders(Long activityId);

    /**
     * 自动取消超时未支付订单（定时任务）
     * @param timeoutMinutes 超时分钟数
     */
    void autoCancelTimeoutOrders(Integer timeoutMinutes);
}
