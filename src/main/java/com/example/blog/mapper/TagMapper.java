package com.example.blog.mapper;

import com.example.blog.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TagMapper {
    // 插入标签
    int insert(Tag tag);
    
    // 根据ID查询标签
    Tag selectById(@Param("id") Long id);
    
    // 根据名称查询标签
    Tag selectByName(@Param("name") String name);
    
    // 查询所有标签
    List<Tag> selectAll();
    
    // 更新标签
    int update(Tag tag);
    
    // 删除标签
    int deleteById(@Param("id") Long id);
    
    // 检查标签名称是否存在
    boolean existsByName(@Param("name") String name);
    
    // 查询热门标签
    List<Tag> selectPopularTags(@Param("limit") int limit);
} 