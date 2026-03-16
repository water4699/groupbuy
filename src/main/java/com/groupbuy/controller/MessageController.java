package com.groupbuy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.groupbuy.common.Result;
import com.groupbuy.entity.Message;
import com.groupbuy.mapper.MessageMapper;
import com.groupbuy.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 站内消息控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageMapper messageMapper;

    /**
     * 获取当前用户的消息列表
     */
    @GetMapping
    public Result<?> listMessages(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer readStatus) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId);
        if (readStatus != null) {
            wrapper.eq(Message::getReadStatus, readStatus);
        }
        wrapper.orderByDesc(Message::getCreateTime);
        return Result.success(messageMapper.selectPage(new Page<>(pageNum, pageSize), wrapper));
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount() {
        Long userId = UserContext.getUserId();
        long count = messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getReadStatus, 0));
        return Result.success(count);
    }

    /**
     * 标记消息为已读
     */
    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        Message msg = messageMapper.selectById(id);
        if (msg != null && msg.getUserId().equals(UserContext.getUserId())) {
            msg.setReadStatus(1);
            messageMapper.updateById(msg);
        }
        return Result.success(null);
    }

    /**
     * 全部标记已读
     */
    @PutMapping("/read-all")
    public Result<Void> markAllRead() {
        Long userId = UserContext.getUserId();
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getUserId, userId)
               .eq(Message::getReadStatus, 0)
               .set(Message::getReadStatus, 1);
        messageMapper.update(null, wrapper);
        return Result.success(null);
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(@PathVariable Long id) {
        Message msg = messageMapper.selectById(id);
        if (msg != null && msg.getUserId().equals(UserContext.getUserId())) {
            messageMapper.deleteById(id);
        }
        return Result.success(null);
    }
}
