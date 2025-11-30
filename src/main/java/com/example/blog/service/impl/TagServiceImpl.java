package com.example.blog.service.impl;

import com.example.blog.entity.Tag;
import com.example.blog.mapper.TagMapper;
import com.example.blog.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    public Tag saveTag(Tag tag) {
        if (tagMapper.existsByName(tag.getName())) {
            throw new RuntimeException("Tag with name '" + tag.getName() + "' already exists");
        }
        tagMapper.insert(tag);
        return tag;
    }

    @Override
    @Transactional(readOnly = true)
    public Tag getTagById(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new RuntimeException("Tag not found with id: " + id);
        }
        return tag;
    }

    @Override
    @Transactional(readOnly = true)
    public Tag getTagByName(String name) {
        Tag tag = tagMapper.selectByName(name);
        if (tag == null) {
            throw new RuntimeException("Tag not found with name: " + name);
        }
        return tag;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tag> getAllTags() {
        return tagMapper.selectAll();
    }

    @Override
    public Tag updateTag(Long id, Tag tag) {
        Tag existingTag = getTagById(id);
        if (!existingTag.getName().equals(tag.getName()) && tagMapper.existsByName(tag.getName())) {
            throw new RuntimeException("Tag with name '" + tag.getName() + "' already exists");
        }
        tag.setId(id);
        tagMapper.update(tag);
        return tag;
    }

    @Override
    public void deleteTag(Long id) {
        tagMapper.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return tagMapper.existsByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tag> getPopularTags() {
        return tagMapper.selectPopularTags(10);
    }
} 