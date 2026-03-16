package com.groupbuy.dto.request;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单请求DTO
 */
@Data
public class OrderRequest {

    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 团购活动ID */
    @NotNull(message = "活动ID不能为空")
    private Long activityId;

    /** 订单商品列表 */
    @NotEmpty(message = "订单商品不能为空")
    private List<OrderItemRequest> items;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    /** 订单备注 */
    private String remark;

    /**
     * 订单商品项
     */
    @Data
    public static class OrderItemRequest {
        /** 商品ID */
        @NotNull(message = "商品ID不能为空")
        private Long productId;
        /** 购买数量 */
        @NotNull(message = "购买数量不能为空")
        private Integer quantity;
    }
}
