package com.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.groupbuy.dto.request.ActivityRequest;
import com.groupbuy.dto.response.ActivityDetailResponse;
import com.groupbuy.dto.response.ActivityResponse;
import com.groupbuy.entity.ActivityProduct;
import com.groupbuy.entity.GroupActivity;
import com.groupbuy.entity.Product;
import com.groupbuy.exception.BusinessException;
import com.groupbuy.mapper.ActivityProductMapper;
import com.groupbuy.mapper.GroupActivityMapper;
import com.groupbuy.mapper.ProductMapper;
import com.groupbuy.service.GroupActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 团购活动服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GroupActivityServiceImpl extends ServiceImpl<GroupActivityMapper, GroupActivity> 
        implements GroupActivityService {

    private final GroupActivityMapper activityMapper;
    private final ActivityProductMapper activityProductMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityResponse createActivity(ActivityRequest request) {
        log.info("创建团购活动: title={}", request.getTitle());
        // 校验活动时间
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BusinessException(400, "结束时间不能早于开始时间");
        }
        // 构建活动实体
        GroupActivity activity = new GroupActivity();
        activity.setTitle(request.getTitle());
        activity.setDescription(request.getDescription());
        activity.setCoverImage(request.getCoverImage());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setMinGroupSize(request.getMinGroupSize() != null ? request.getMinGroupSize() : 1);
        activity.setCurrentSize(0);
        activity.setStatus(0); // 未开始
        activity.setDeliveryAddress(request.getDeliveryAddress());
        activity.setDeliveryTime(request.getDeliveryTime());
        activity.setTotalAmount(BigDecimal.ZERO);
        activity.setDeleted(0);
        // 保存活动
        this.save(activity);
        // 保存活动商品关联
        if (request.getProducts() != null && !request.getProducts().isEmpty()) {
            for (ActivityRequest.ActivityProductItem item : request.getProducts()) {
                ActivityProduct ap = new ActivityProduct();
                ap.setActivityId(activity.getId());
                ap.setProductId(item.getProductId());
                ap.setActivityPrice(item.getActivityPrice());
                ap.setActivityStock(item.getActivityStock());
                ap.setSoldQuantity(0);
                ap.setLimitQuantity(item.getLimitQuantity() != null ? item.getLimitQuantity() : 0);
                activityProductMapper.insert(ap);
            }
        }
        log.info("团购活动创建成功: activityId={}", activity.getId());
        return ActivityResponse.fromEntity(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityResponse updateActivity(Long id, ActivityRequest request) {
        log.info("更新团购活动: activityId={}", id);
        GroupActivity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() != 0) {
            throw new BusinessException(400, "只能编辑未开始的活动");
        }
        // 更新活动信息
        activity.setTitle(request.getTitle());
        activity.setDescription(request.getDescription());
        activity.setCoverImage(request.getCoverImage());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        if (request.getMinGroupSize() != null) {
            activity.setMinGroupSize(request.getMinGroupSize());
        }
        activity.setDeliveryAddress(request.getDeliveryAddress());
        activity.setDeliveryTime(request.getDeliveryTime());
        this.updateById(activity);
        // 更新活动商品（先删后增）
        if (request.getProducts() != null) {
            activityProductMapper.deleteByActivityId(id);
            for (ActivityRequest.ActivityProductItem item : request.getProducts()) {
                ActivityProduct ap = new ActivityProduct();
                ap.setActivityId(id);
                ap.setProductId(item.getProductId());
                ap.setActivityPrice(item.getActivityPrice());
                ap.setActivityStock(item.getActivityStock());
                ap.setSoldQuantity(0);
                ap.setLimitQuantity(item.getLimitQuantity() != null ? item.getLimitQuantity() : 0);
                activityProductMapper.insert(ap);
            }
        }
        log.info("团购活动更新成功: activityId={}", id);
        return ActivityResponse.fromEntity(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelActivity(Long id) {
        log.info("取消团购活动: activityId={}", id);
        GroupActivity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() == 2) {
            throw new BusinessException(400, "已结束的活动无法取消");
        }
        activity.setStatus(2); // 已结束
        boolean result = this.updateById(activity);
        log.info("团购活动取消成功: activityId={}", id);
        return result;
    }

    @Override
    public ActivityDetailResponse getActivityDetail(Long id) {
        log.info("查询活动详情: activityId={}", id);
        if (id == null) {
            throw new BusinessException(400, "活动ID不能为空");
        }
        GroupActivity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        // 构建详情响应
        ActivityDetailResponse response = new ActivityDetailResponse();
        response.setId(activity.getId());
        response.setTitle(activity.getTitle());
        response.setDescription(activity.getDescription());
        response.setCoverImage(activity.getCoverImage());
        response.setStartTime(activity.getStartTime());
        response.setEndTime(activity.getEndTime());
        response.setMinGroupSize(activity.getMinGroupSize());
        response.setCurrentSize(activity.getCurrentSize());
        response.setStatus(activity.getStatus());
        response.setStatusDesc(getStatusDesc(activity.getStatus()));
        response.setDeliveryAddress(activity.getDeliveryAddress());
        response.setDeliveryTime(activity.getDeliveryTime());
        // 查询活动商品列表
        List<ActivityProduct> activityProducts = activityProductMapper.selectByActivityId(id);
        List<ActivityDetailResponse.ActivityProductResponse> productResponses = new ArrayList<>();
        for (ActivityProduct ap : activityProducts) {
            Product product = productMapper.selectById(ap.getProductId());
            if (product != null) {
                ActivityDetailResponse.ActivityProductResponse pr = new ActivityDetailResponse.ActivityProductResponse();
                pr.setProductId(product.getId());
                pr.setProductName(product.getName());
                pr.setProductImage(product.getMainImage());
                pr.setOriginalPrice(product.getOriginalPrice());
                pr.setActivityPrice(ap.getActivityPrice());
                pr.setActivityStock(ap.getActivityStock());
                pr.setSoldQuantity(ap.getSoldQuantity());
                pr.setLimitQuantity(ap.getLimitQuantity());
                productResponses.add(pr);
            }
        }
        response.setProducts(productResponses);
        return response;
    }

    @Override
    public IPage<ActivityResponse> listActivities(Integer pageNum, Integer pageSize,
                                                  Long leaderId, Integer status, String keyword) {
        log.info("分页查询活动: pageNum={}, pageSize={}, status={}", pageNum, pageSize, status);
        Page<GroupActivity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<GroupActivity> wrapper = new LambdaQueryWrapper<>();
        if (leaderId != null) {
            wrapper.eq(GroupActivity::getLeaderId, leaderId);
        }
        if (status != null) {
            wrapper.eq(GroupActivity::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(GroupActivity::getTitle, keyword);
        }
        wrapper.orderByDesc(GroupActivity::getCreateTime);
        IPage<GroupActivity> activityPage = this.page(page, wrapper);
        return activityPage.convert(ActivityResponse::fromEntity);
    }

    @Override
    public List<ActivityResponse> getOngoingActivities() {
        log.info("查询进行中的活动");
        LambdaQueryWrapper<GroupActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupActivity::getStatus, 1) // 进行中
               .orderByDesc(GroupActivity::getCreateTime);
        List<GroupActivity> activities = this.list(wrapper);
        return activities.stream()
                .map(ActivityResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<ActivityResponse> getLeaderActivities(Long leaderId) {
        log.info("查询团长活动: leaderId={}", leaderId);
        if (leaderId == null) {
            throw new BusinessException(400, "团长ID不能为空");
        }
        LambdaQueryWrapper<GroupActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupActivity::getLeaderId, leaderId)
               .orderByDesc(GroupActivity::getCreateTime);
        List<GroupActivity> activities = this.list(wrapper);
        return activities.stream()
                .map(ActivityResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startActivity(Long id) {
        log.info("启动活动: activityId={}", id);
        GroupActivity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() != 0) {
            throw new BusinessException(400, "只能启动未开始的活动");
        }
        activity.setStatus(1); // 进行中
        boolean result = this.updateById(activity);
        log.info("活动启动成功: activityId={}", id);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean endActivity(Long id) {
        log.info("结束活动: activityId={}", id);
        GroupActivity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() == 2) {
            throw new BusinessException(400, "活动已结束");
        }
        activity.setStatus(2); // 已结束
        boolean result = this.updateById(activity);
        log.info("活动结束成功: activityId={}", id);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndUpdateActivityStatus() {
        log.info("检查并更新活动状态");
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        // 未开始 → 进行中
        LambdaQueryWrapper<GroupActivity> startWrapper = new LambdaQueryWrapper<>();
        startWrapper.eq(GroupActivity::getStatus, 0).le(GroupActivity::getStartTime, now);
        List<GroupActivity> toStart = this.list(startWrapper);
        for (GroupActivity a : toStart) {
            a.setStatus(1);
            this.updateById(a);
            log.info("活动自动启动: id={}", a.getId());
        }
        // 进行中 → 已结束
        LambdaQueryWrapper<GroupActivity> endWrapper = new LambdaQueryWrapper<>();
        endWrapper.eq(GroupActivity::getStatus, 1).le(GroupActivity::getEndTime, now);
        List<GroupActivity> toEnd = this.list(endWrapper);
        for (GroupActivity a : toEnd) {
            a.setStatus(2);
            this.updateById(a);
            log.info("活动自动结束: id={}", a.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addActivityProduct(Long activityId, Long productId,
                                      BigDecimal activityPrice, Integer activityStock) {
        log.info("添加活动商品: activityId={}, productId={}", activityId, productId);
        GroupActivity activity = this.getById(activityId);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() != 0) {
            throw new BusinessException(400, "只能编辑未开始的活动");
        }
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        // 检查是否已添加
        ActivityProduct existing = activityProductMapper.selectByActivityAndProduct(activityId, productId);
        if (existing != null) {
            throw new BusinessException(400, "该商品已添加到活动中");
        }
        ActivityProduct ap = new ActivityProduct();
        ap.setActivityId(activityId);
        ap.setProductId(productId);
        ap.setActivityPrice(activityPrice);
        ap.setActivityStock(activityStock);
        ap.setSoldQuantity(0);
        ap.setLimitQuantity(0);
        activityProductMapper.insert(ap);
        log.info("活动商品添加成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeActivityProduct(Long activityId, Long productId) {
        log.info("移除活动商品: activityId={}, productId={}", activityId, productId);
        GroupActivity activity = this.getById(activityId);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() != 0) {
            throw new BusinessException(400, "只能编辑未开始的活动");
        }
        int rows = activityProductMapper.deleteByActivityAndProduct(activityId, productId);
        log.info("活动商品移除成功: rows={}", rows);
        return rows > 0;
    }

    /**
     * 获取状态描述
     */
    private String getStatusDesc(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "未开始";
            case 1: return "进行中";
            case 2: return "已结束";
            default: return "未知";
        }
    }
}
