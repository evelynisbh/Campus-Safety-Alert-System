package com.example.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.blog.entity.AlertSubscription;
import com.example.blog.mapper.AlertSubscriptionMapper;
import com.example.blog.service.AlertSubscriptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 警情订阅服务实现
 */
@Service
public class AlertSubscriptionServiceImpl extends ServiceImpl<AlertSubscriptionMapper, AlertSubscription> implements AlertSubscriptionService {

    @Override
    @Transactional
    public boolean createSubscription(AlertSubscription subscription) {
        subscription.setCreatedAt(LocalDateTime.now());
        subscription.setUpdatedAt(LocalDateTime.now());
        return save(subscription);
    }

    @Override
    @Transactional
    public boolean updateSubscription(AlertSubscription subscription) {
        subscription.setUpdatedAt(LocalDateTime.now());
        return updateById(subscription);
    }

    @Override
    @Transactional
    public boolean deleteSubscription(Long id) {
        return removeById(id);
    }

    @Override
    public AlertSubscription getSubscriptionById(Long id) {
        return getById(id);
    }

    @Override
    public AlertSubscription getUserSubscription(Long userId) {
        LambdaQueryWrapper<AlertSubscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlertSubscription::getUserId, userId);
        // 按创建时间降序，获取最新的一条
        wrapper.orderByDesc(AlertSubscription::getCreatedAt);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public IPage<AlertSubscription> getSubscriptionPage(Page<AlertSubscription> page, Long userId) {
        if (userId != null) {
            return baseMapper.selectPageByUserId(page, userId);
        } else {
            LambdaQueryWrapper<AlertSubscription> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(AlertSubscription::getCreatedAt);
            return page(page, wrapper);
        }
    }
} 