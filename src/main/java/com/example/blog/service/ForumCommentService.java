package com.example.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.ForumComment;

/**
 * 论坛评论服务接口
 */
public interface ForumCommentService {
    
    /**
     * 创建评论
     * 
     * @param comment 评论内容
     * @return 创建的评论
     */
    ForumComment createComment(ForumComment comment);
    
    /**
     * 根据ID获取评论
     * 
     * @param id 评论ID
     * @return 评论对象
     */
    ForumComment getCommentById(Long id);
    
    /**
     * 根据帖子ID分页获取评论
     * 
     * @param postId 帖子ID
     * @param current 当前页
     * @param size 页大小
     * @return 评论分页列表
     */
    Page<ForumComment> getCommentsByPostId(Long postId, Integer current, Integer size);
    
    /**
     * 更新评论内容
     * 
     * @param id 评论ID
     * @param content 新的评论内容
     * @return 更新后的评论
     */
    ForumComment updateComment(Long id, String content);
    
    /**
     * 删除评论
     * 
     * @param id 评论ID
     */
    void deleteComment(Long id);
    
    /**
     * 获取帖子的评论数量
     * 
     * @param postId 帖子ID
     * @return 评论数量
     */
    int getCommentCount(Long postId);
} 