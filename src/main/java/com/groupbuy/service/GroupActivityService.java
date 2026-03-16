package com.groupbuy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.groupbuy.dto.request.ActivityRequest;
import com.groupbuy.dto.response.ActivityDetailResponse;
import com.groupbuy.dto.response.ActivityResponse;
import com.groupbuy.entity.GroupActivity;

import java.util.List;

/**
 * 团购活动服务接口
 */
public interface GroupActivityService extends IService<GroupActivity> {

    /**
     * 创建团购活动
     * @param request 活动信息（含活动商品列表）
     * @return 创建成功的活动信息
     */
    ActivityResponse createActivity(ActivityRequest request);

    /**
     * 更新活动信息
     * @param id 活动ID
     * @param request 活动信息
     * @return 更新后的活动信息
     */
    ActivityResponse updateActivity(Long id, ActivityRequest request);

    /**
     * 取消活动
     * @param id 活动ID
     * @return 是否取消成功
     */
    boolean cancelActivity(Long id);

    /**
     * 获取活动详情（含活动商品列表）
     * @param id 活动ID
     * @return 活动详情
     */
    ActivityDetailResponse getActivityDetail(Long id);

    /**
     * 分页查询活动列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param leaderId 团长ID（可选）
     * @param status 状态（可选）
     * @param keyword 关键词（可选）
     * @return 分页活动列表
     */
    IPage<ActivityResponse> listActivities(Integer pageNum, Integer pageSize,
                                           Long leaderId, Integer status, String keyword);

    /**
     * 获取进行中的活动列表（首页展示）
     * @return 活动列表
     */
    List<ActivityResponse> getOngoingActivities();

    /**
     * 获取团长的活动列表
     * @param leaderId 团长ID
     * @return 活动列表
     */
    List<ActivityResponse> getLeaderActivities(Long leaderId);

    /**
     * 开始活动（将状态改为进行中）
     * @param id 活动ID
     * @return 是否操作成功
     */
    boolean startActivity(Long id);

    /**
     * 结束活动
     * @param id 活动ID
     * @return 是否操作成功
     */
    boolean endActivity(Long id);

    /**
     * 检查并更新活动状态（定时任务调用）
     * 自动开始到时间的活动，自动结束过期的活动
     */
    void checkAndUpdateActivityStatus();

    /**
     * 添加活动商品
     * @param activityId 活动ID
     * @param productId 商品ID
     * @param activityPrice 活动价格
     * @param activityStock 活动库存
     * @return 是否添加成功
     */
    boolean addActivityProduct(Long activityId, Long productId, 
                               java.math.BigDecimal activityPrice, Integer activityStock);

    /**
     * 移除活动商品
     * @param activityId 活动ID
     * @param productId 商品ID
     * @return 是否移除成功
     */
    boolean removeActivityProduct(Long activityId, Long productId);
}
