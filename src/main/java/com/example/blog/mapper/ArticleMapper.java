package com.example.blog.mapper;

import com.example.blog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ArticleMapper {
    // 插入文章
    int insert(Article article);
    
    // 根据ID查询文章
    Article selectById(@Param("id") Long id);
    
    // 查询所有文章
    List<Article> selectAll();
    
    // 根据标签ID查询文章
    List<Article> selectByTagId(@Param("tagId") Long tagId);
    
    // 根据标题模糊查询文章
    List<Article> selectByTitle(@Param("title") String title);
    
    // 更新文章
    int update(Article article);
    
    // 删除文章
    int deleteById(@Param("id") Long id);
    
    // 增加浏览次数
    int incrementViewCount(@Param("id") Long id);
    
    // 查询热门文章
    List<Article> selectTopArticles();
    
    // 查询最新文章
    List<Article> selectLatestArticles();
} 