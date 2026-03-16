package com.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.groupbuy.dto.request.OrderRequest;
import com.groupbuy.dto.response.OrderDetailResponse;
import com.groupbuy.dto.response.OrderResponse;
import com.groupbuy.entity.*;
import com.groupbuy.exception.BusinessException;
import com.groupbuy.mapper.*;
import com.groupbuy.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 * 订单状态流转：0-待支付 → 1-已支付 → 2-配送中 → 3-已完成 → 5-已退款
 *                           ↓                              ↑
 *                     4-已取消                         申请退款
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final GroupActivityMapper activityMapper;
    private final ActivityProductMapper activityProductMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(OrderRequest request) {
        log.info("创建订单: activityId={}, userId={}", request.getActivityId(), request.getUserId());
        // 校验活动是否存在且进行中
        GroupActivity activity = activityMapper.selectById(request.getActivityId());
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() != 1) {
            throw new BusinessException(400, "活动未在进行中");
        }
        // 生成订单编号
        String orderNo = generateOrderNo();
        // 计算订单金额并构建订单明细
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            // 查询活动商品
            ActivityProduct ap = activityProductMapper.selectByActivityAndProduct(
                    request.getActivityId(), itemReq.getProductId());
            if (ap == null) {
                throw new BusinessException(400, "商品不在活动中");
            }
            // 校验库存
            int remainStock = ap.getActivityStock() - ap.getSoldQuantity();
            if (remainStock < itemReq.getQuantity()) {
                throw new BusinessException(400, "商品库存不足");
            }
            // 查询商品信息
            Product product = productMapper.selectById(itemReq.getProductId());
            if (product == null) {
                throw new BusinessException(404, "商品不存在");
            }
            // 计算小计
            BigDecimal price = ap.getActivityPrice() != null ? ap.getActivityPrice() : product.getGroupPrice();
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
            // 构建订单明细
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setPrice(price);
            item.setQuantity(itemReq.getQuantity());
            item.setSubtotal(subtotal);
            orderItems.add(item);
        }
        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(request.getUserId());
        order.setActivityId(request.getActivityId());
        order.setLeaderId(activity.getLeaderId());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setStatus(0); // 待支付
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());
        order.setRemark(request.getRemark());
        order.setDeleted(0);
        this.save(order);
        // 保存订单明细
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }
        log.info("订单创建成功: orderId={}, orderNo={}", order.getId(), orderNo);
        return OrderResponse.fromEntity(order);
    }

    @Override
    public OrderDetailResponse getOrderDetail(Long id) {
        if (id == null) {
            throw new BusinessException(400, "订单ID不能为空");
        }
        Order order = this.getById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return buildOrderDetailResponse(order);
    }

    @Override
    public OrderDetailResponse getOrderByOrderNo(String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            throw new BusinessException(400, "订单编号不能为空");
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = this.getOne(wrapper);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return buildOrderDetailResponse(order);
    }

    @Override
    public IPage<OrderResponse> listUserOrders(Integer pageNum, Integer pageSize, Long userId, Integer status) {
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        IPage<Order> orderPage = this.page(page, wrapper);
        return orderPage.convert(OrderResponse::fromEntity);
    }

    @Override
    public IPage<OrderResponse> listLeaderOrders(Integer pageNum, Integer pageSize, Long leaderId, Integer status) {
        if (leaderId == null) {
            throw new BusinessException(400, "团长ID不能为空");
        }
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getLeaderId, leaderId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        IPage<Order> orderPage = this.page(page, wrapper);
        return orderPage.convert(OrderResponse::fromEntity);
    }

    @Override
    public IPage<OrderResponse> listAllOrders(Integer pageNum, Integer pageSize, Integer status, String keyword) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Order::getOrderNo, keyword);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        IPage<Order> orderPage = this.page(page, wrapper);
        return orderPage.convert(OrderResponse::fromEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId) {
        log.info("支付订单: orderId={}", orderId);
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(400, "订单状态不允许支付");
        }
        // 扣减活动商品库存 + 增加销量
        List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
        for (OrderItem item : items) {
            productMapper.decreaseStock(item.getProductId(), item.getQuantity());
            productMapper.increaseSales(item.getProductId(), item.getQuantity());
        }
        // 更新活动参团人数
        activityMapper.updateCurrentSize(order.getActivityId(), 1);
        // 更新订单状态为已支付
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        boolean result = this.updateById(order);
        log.info("订单支付成功: orderId={}", orderId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId) {
        log.info("取消订单: orderId={}", orderId);
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(400, "只能取消待支付的订单");
        }
        order.setStatus(4); // 已取消
        boolean result = this.updateById(order);
        log.info("订单取消成功: orderId={}", orderId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deliverOrder(Long orderId) {
        log.info("订单发货: orderId={}", orderId);
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException(400, "只能对已支付订单发货");
        }
        order.setStatus(2); // 配送中
        order.setDeliveryTime(LocalDateTime.now());
        boolean result = this.updateById(order);
        log.info("订单发货成功: orderId={}", orderId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmReceive(Long orderId) {
        log.info("确认收货: orderId={}", orderId);
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException(400, "只能确认配送中的订单");
        }
        order.setStatus(3); // 已完成
        order.setCompleteTime(LocalDateTime.now());
        boolean result = this.updateById(order);
        log.info("订单确认收货成功: orderId={}", orderId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyRefund(Long orderId, String reason) {
        log.info("申请退款: orderId={}, reason={}", orderId, reason);
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 只有已支付或已完成的订单可以申请退款
        if (order.getStatus() != 1 && order.getStatus() != 3) {
            throw new BusinessException(400, "当前订单状态不允许申请退款");
        }
        order.setRemark((order.getRemark() != null ? order.getRemark() + " | " : "") + "退款原因: " + reason);
        order.setStatus(5); // 已退款（简化流程，直接退款）
        boolean result = this.updateById(order);
        // 退款成功后恢复库存
        if (result) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
            for (OrderItem item : items) {
                productMapper.decreaseStock(item.getProductId(), -item.getQuantity()); // 负数即恢复
            }
        }
        log.info("退款处理完成: orderId={}", orderId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean processRefund(Long orderId, boolean approved) {
        log.info("处理退款: orderId={}, approved={}", orderId, approved);
        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (approved) {
            order.setStatus(5); // 已退款
        } else {
            order.setStatus(1); // 恢复已支付状态
            order.setRemark((order.getRemark() != null ? order.getRemark() + " | " : "") + "退款被拒绝");
        }
        return this.updateById(order);
    }

    @Override
    public List<OrderResponse> getActivityOrders(Long activityId) {
        if (activityId == null) {
            throw new BusinessException(400, "活动ID不能为空");
        }
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getActivityId, activityId)
               .orderByDesc(Order::getCreateTime);
        List<Order> orders = this.list(wrapper);
        return orders.stream()
                .map(OrderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelTimeoutOrders(Integer timeoutMinutes) {
        log.info("自动取消超时订单: timeoutMinutes={}", timeoutMinutes);
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(timeoutMinutes);
        // 查询超时未支付订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 0) // 待支付
               .lt(Order::getCreateTime, deadline);
        List<Order> timeoutOrders = this.list(wrapper);
        int count = 0;
        for (Order order : timeoutOrders) {
            order.setStatus(4); // 已取消
            order.setRemark((order.getRemark() != null ? order.getRemark() + " | " : "") + "超时自动取消");
            this.updateById(order);
            count++;
        }
        if (count > 0) {
            log.info("自动取消超时订单完成: 共取消{}笔", count);
        }
    }

    /** 生成订单编号 */
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "GB" + timestamp + uuid;
    }

    /** 构建订单详情响应 */
    private OrderDetailResponse buildOrderDetailResponse(Order order) {
        OrderDetailResponse response = new OrderDetailResponse();
        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setUserId(order.getUserId());
        response.setActivityId(order.getActivityId());
        response.setLeaderId(order.getLeaderId());
        response.setTotalAmount(order.getTotalAmount());
        response.setPayAmount(order.getPayAmount());
        response.setStatus(order.getStatus());
        response.setStatusDesc(OrderResponse.getStatusDesc(order.getStatus()));
        response.setReceiverName(order.getReceiverName());
        response.setReceiverPhone(order.getReceiverPhone());
        response.setReceiverAddress(order.getReceiverAddress());
        response.setRemark(order.getRemark());
        response.setCreateTime(order.getCreateTime());
        response.setPayTime(order.getPayTime());
        response.setDeliveryTime(order.getDeliveryTime());
        response.setCompleteTime(order.getCompleteTime());
        // 查询订单明细
        List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
        List<OrderDetailResponse.OrderItemResponse> itemResponses = new ArrayList<>();
        for (OrderItem item : items) {
            OrderDetailResponse.OrderItemResponse ir = new OrderDetailResponse.OrderItemResponse();
            ir.setProductId(item.getProductId());
            ir.setProductName(item.getProductName());
            ir.setProductImage(item.getProductImage());
            ir.setPrice(item.getPrice());
            ir.setQuantity(item.getQuantity());
            ir.setSubtotal(item.getSubtotal());
            itemResponses.add(ir);
        }
        response.setItems(itemResponses);
        return response;
    }
}
