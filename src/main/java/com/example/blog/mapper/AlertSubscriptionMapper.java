package com.example.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.AlertSubscription;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 警情订阅Mapper接口
 */
@Repository
public interface AlertSubscriptionMapper extends BaseMapper<AlertSubscription> {
    
    /**
     * 根据用户ID分页查询订阅记录
     *
     * @param page 分页参数
     * @param userId 用户ID
     * @return 分页结果
     */
    IPage<AlertSubscription> selectPageByUserId(Page<AlertSubscription> page, @Param("userId") Long userId);
} 