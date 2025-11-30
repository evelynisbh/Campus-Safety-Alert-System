package com.example.blog.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.ForumPost;
import com.example.blog.mapper.ForumPostMapper;
import com.example.blog.service.ForumPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ForumPostServiceImpl implements ForumPostService {
    
    @Autowired
    private ForumPostMapper forumPostMapper;

    @Override
    public Page<ForumPost> getForumPosts(Integer current, Integer size, String category, String status, String search) {
        Page<ForumPost> page = new Page<>(current, size);
        return forumPostMapper.selectForumPosts(page, category, status, search);
    }

    @Override
    public ForumPost getForumPostById(Long id) {
        return forumPostMapper.selectById(id);
    }

    @Override
    @Transactional
    public ForumPost createForumPost(ForumPost forumPost) {
        forumPost.setStatus("active");
        forumPost.setViewCount(0);
        forumPost.setLikeCount(0);
        forumPost.setCommentCount(0);
        forumPostMapper.insert(forumPost);
        return forumPost;
    }

    @Override
    @Transactional
    public ForumPost updateForumPost(Long id, ForumPost forumPost) {
        ForumPost existingPost = forumPostMapper.selectById(id);
        if (existingPost == null) {
            throw new RuntimeException("帖子不存在");
        }
        forumPost.setId(id);
        forumPostMapper.updateById(forumPost);
        return forumPost;
    }

    @Override
    @Transactional
    public void deleteForumPost(Long id) {
        forumPostMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        ForumPost post = new ForumPost();
        post.setId(id);
        post.setStatus(status);
        forumPostMapper.updateById(post);
    }

    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        ForumPost post = forumPostMapper.selectById(id);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            forumPostMapper.updateById(post);
        }
    }

    @Override
    @Transactional
    public void incrementLikeCount(Long id) {
        ForumPost post = forumPostMapper.selectById(id);
        if (post != null) {
            post.setLikeCount(post.getLikeCount() + 1);
            forumPostMapper.updateById(post);
        }
    }

    @Override
    @Transactional
    public void incrementCommentCount(Long id) {
        ForumPost post = forumPostMapper.selectById(id);
        if (post != null) {
            post.setCommentCount(post.getCommentCount() + 1);
            forumPostMapper.updateById(post);
        }
    }
} 