package com.prs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.prs.common.BusinessException;
import com.prs.entity.ResourceTag;
import com.prs.entity.Tag;
import com.prs.mapper.ResourceTagMapper;
import com.prs.mapper.TagMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagService {

    private static final Logger log = LoggerFactory.getLogger(TagService.class);
    private static final int MAX_TAG_NAME_LENGTH = 20;
    private static final int MAX_TAGS_PER_RESOURCE = 5;

    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private ResourceTagMapper resourceTagMapper;

    public List<Tag> getAllTags() {
        return tagMapper.selectList(
                new LambdaQueryWrapper<Tag>()
                        .orderByDesc(Tag::getUseCount)
                        .orderByAsc(Tag::getId));
    }

    public List<Tag> getHotTags(int limit) {
        return tagMapper.selectList(
                new LambdaQueryWrapper<Tag>()
                        .orderByDesc(Tag::getUseCount)
                        .last("LIMIT " + limit));
    }

    public Tag getTagById(Long id) {
        return tagMapper.selectById(id);
    }

    public void validateTagName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("标签名称不能为空");
        }
        String trimmedName = name.trim();
        if (trimmedName.length() > MAX_TAG_NAME_LENGTH) {
            throw new BusinessException("标签名称不能超过" + MAX_TAG_NAME_LENGTH + "个字符");
        }
    }

    public void validateTagCount(List<Long> tagIds) {
        if (tagIds != null && tagIds.size() > MAX_TAGS_PER_RESOURCE) {
            throw new BusinessException("每个资源最多关联" + MAX_TAGS_PER_RESOURCE + "个标签");
        }
    }

    public void createTag(Tag tag) {
        validateTagName(tag.getName());
        String trimmedName = tag.getName().trim();

        Tag existing = tagMapper.selectOne(
                new LambdaQueryWrapper<Tag>().eq(Tag::getName, trimmedName));
        if (existing != null) {
            throw new BusinessException("标签名称已存在");
        }

        tag.setName(trimmedName);
        if (tag.getUseCount() == null) {
            tag.setUseCount(0);
        }
        tagMapper.insert(tag);
        log.info("创建标签: {}", tag.getName());
    }

    public void updateTag(Long id, Tag tag) {
        Tag existing = tagMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("标签不存在");
        }

        if (tag.getName() != null) {
            validateTagName(tag.getName());
            String trimmedName = tag.getName().trim();

            Tag duplicate = tagMapper.selectOne(
                    new LambdaQueryWrapper<Tag>()
                            .eq(Tag::getName, trimmedName)
                            .ne(Tag::getId, id));
            if (duplicate != null) {
                throw new BusinessException("标签名称已存在");
            }

            existing.setName(trimmedName);
        }

        tagMapper.updateById(existing);
        log.info("更新标签: id={}, name={}", id, existing.getName());
    }

    public void deleteTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }

        long relationCount = resourceTagMapper.selectCount(
                new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getTagId, id));
        if (relationCount > 0) {
            throw new BusinessException("该标签已被" + relationCount + "个资源使用，无法删除");
        }

        tagMapper.deleteById(id);
        log.info("删除标签: id={}, name={}", id, tag.getName());
    }

    public List<Tag> searchTags(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTags();
        }
        return tagMapper.selectList(
                new LambdaQueryWrapper<Tag>()
                        .like(Tag::getName, keyword.trim())
                        .orderByDesc(Tag::getUseCount));
    }
}
