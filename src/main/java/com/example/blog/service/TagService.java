package com.example.blog.service;

import com.example.blog.entity.Tag;
import java.util.List;

public interface TagService {
    // 保存标签
    Tag saveTag(Tag tag);
    
    // 根据ID获取标签
    Tag getTagById(Long id);
    
    // 根据名称获取标签
    Tag getTagByName(String name);
    
    // 获取所有标签
    List<Tag> getAllTags();
    
    // 更新标签
    Tag updateTag(Long id, Tag tag);
    
    // 删除标签
    void deleteTag(Long id);
    
    // 检查标签名称是否存在
    boolean existsByName(String name);
    
    // 获取热门标签
    List<Tag> getPopularTags();
} 