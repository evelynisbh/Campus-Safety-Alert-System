package com.example.blog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.blog.entity.AlertSubscription;

/**
 * 警情订阅服务接口
 */
public interface AlertSubscriptionService extends IService<AlertSubscription> {
    
    /**
     * 创建订阅
     *
     * @param subscription 订阅信息
     * @return 是否成功
     */
    boolean createSubscription(AlertSubscription subscription);
    
    /**
     * 更新订阅
     *
     * @param subscription 订阅信息
     * @return 是否成功
     */
    boolean updateSubscription(AlertSubscription subscription);
    
    /**
     * 删除订阅
     *
     * @param id 订阅ID
     * @return 是否成功
     */
    boolean deleteSubscription(Long id);
    
    /**
     * 根据ID获取订阅
     *
     * @param id 订阅ID
     * @return 订阅信息
     */
    AlertSubscription getSubscriptionById(Long id);
    
    /**
     * 获取用户的订阅
     *
     * @param userId 用户ID
     * @return 订阅信息，如果不存在则返回null
     */
    AlertSubscription getUserSubscription(Long userId);
    
    /**
     * 分页查询订阅
     *
     * @param page 分页参数
     * @param userId 用户ID，如果为null则查询所有
     * @return 分页结果
     */
    IPage<AlertSubscription> getSubscriptionPage(Page<AlertSubscription> page, Long userId);
} 