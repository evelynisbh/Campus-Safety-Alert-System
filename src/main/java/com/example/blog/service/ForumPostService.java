package com.example.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.entity.ForumPost;

public interface ForumPostService {
    Page<ForumPost> getForumPosts(Integer current, Integer size, String category, String status, String search);
    ForumPost getForumPostById(Long id);
    ForumPost createForumPost(ForumPost forumPost);
    ForumPost updateForumPost(Long id, ForumPost forumPost);
    void deleteForumPost(Long id);
    void updateStatus(Long id, String status);
    void incrementViewCount(Long id);
    void incrementLikeCount(Long id);
    void incrementCommentCount(Long id);
} 