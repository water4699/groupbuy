package com.groupbuy.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.groupbuy.common.Result;
import com.groupbuy.dto.request.OrderRequest;
import com.groupbuy.dto.response.OrderDetailResponse;
import com.groupbuy.dto.response.OrderResponse;
import com.groupbuy.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 订单管理控制器
 * 提供订单的创建、查询、状态流转等接口
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单（用户）
     * POST /api/orders
     */
    @PostMapping("/orders")
    public Result<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        log.info("创建订单请求: userId={}, activityId={}", request.getUserId(), request.getActivityId());
        OrderResponse response = orderService.createOrder(request);
        return Result.success("订单创建成功", response);
    }

    /**
     * 获取订单详情
     * GET /api/orders/{id}
     */
    @GetMapping("/orders/{id}")
    public Result<OrderDetailResponse> getOrderDetail(@PathVariable Long id) {
        log.info("查询订单详情: orderId={}", id);
        return Result.success(orderService.getOrderDetail(id));
    }

    /**
     * 根据订单编号查询订单
     * GET /api/orders/no/{orderNo}
     */
    @GetMapping("/orders/no/{orderNo}")
    public Result<OrderDetailResponse> getOrderByOrderNo(@PathVariable String orderNo) {
        log.info("根据订单编号查询: orderNo={}", orderNo);
        return Result.success(orderService.getOrderByOrderNo(orderNo));
    }

    /**
     * 查询我的订单（用户）
     * GET /api/user/orders
     */
    @GetMapping("/user/orders")
    public Result<IPage<OrderResponse>> listMyOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long userId,
            @RequestParam(required = false) Integer status) {
        log.info("查询用户订单: userId={}, status={}", userId, status);
        return Result.success(orderService.listUserOrders(pageNum, pageSize, userId, status));
    }

    /**
     * 查询团长订单（团长）
     * GET /api/leader/orders
     */
    @GetMapping("/leader/orders")
    public Result<IPage<OrderResponse>> listLeaderOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long leaderId,
            @RequestParam(required = false) Integer status) {
        log.info("查询团长订单: leaderId={}, status={}", leaderId, status);
        return Result.success(orderService.listLeaderOrders(pageNum, pageSize, leaderId, status));
    }

    /**
     * 查询所有订单（管理员）
     * GET /api/admin/orders
     */
    @GetMapping("/admin/orders")
    public Result<IPage<OrderResponse>> listAllOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        log.info("查询所有订单: status={}, keyword={}", status, keyword);
        return Result.success(orderService.listAllOrders(pageNum, pageSize, status, keyword));
    }

    /**
     * 支付订单（用户）
     * PUT /api/orders/{id}/pay
     */
    @PutMapping("/orders/{id}/pay")
    public Result<Void> payOrder(@PathVariable Long id) {
        log.info("支付订单请求: orderId={}", id);
        orderService.payOrder(id);
        return Result.success("支付成功", null);
    }

    /**
     * 取消订单（用户）
     * PUT /api/orders/{id}/cancel
     */
    @PutMapping("/orders/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        log.info("取消订单请求: orderId={}", id);
        orderService.cancelOrder(id);
        return Result.success("订单取消成功", null);
    }

    /**
     * 订单发货（团长）
     * PUT /api/orders/{id}/deliver
     */
    @PutMapping("/orders/{id}/deliver")
    public Result<Void> deliverOrder(@PathVariable Long id) {
        log.info("订单发货请求: orderId={}", id);
        orderService.deliverOrder(id);
        return Result.success("发货成功", null);
    }

    /**
     * 确认收货（用户）
     * PUT /api/orders/{id}/confirm
     */
    @PutMapping("/orders/{id}/confirm")
    public Result<Void> confirmReceive(@PathVariable Long id) {
        log.info("确认收货请求: orderId={}", id);
        orderService.confirmReceive(id);
        return Result.success("确认收货成功", null);
    }

    /**
     * 申请退款（用户）
     * PUT /api/orders/{id}/refund
     */
    @PutMapping("/orders/{id}/refund")
    public Result<Void> applyRefund(@PathVariable Long id, @RequestParam String reason) {
        log.info("申请退款请求: orderId={}", id);
        orderService.applyRefund(id, reason);
        return Result.success("退款申请已提交", null);
    }

    /**
     * 处理退款（团长/管理员）
     * PUT /api/orders/{id}/refund/process
     */
    @PutMapping("/orders/{id}/refund/process")
    public Result<Void> processRefund(@PathVariable Long id, @RequestParam boolean approved) {
        log.info("处理退款请求: orderId={}, approved={}", id, approved);
        orderService.processRefund(id, approved);
        return Result.success("退款处理完成", null);
    }

    /**
     * 获取活动订单列表（团长/管理员）
     * GET /api/activities/{activityId}/orders
     */
    @GetMapping("/activities/{activityId}/orders")
    public Result<List<OrderResponse>> getActivityOrders(@PathVariable Long activityId) {
        log.info("查询活动订单: activityId={}", activityId);
        return Result.success(orderService.getActivityOrders(activityId));
    }
}
