package com.prs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.prs.common.BusinessException;
import com.prs.common.XssUtils;
import com.prs.dto.ResourceRequest;
import com.prs.entity.*;
import com.prs.mapper.*;
import com.prs.service.recommend.RecommendEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ResourceService {

    private static final Logger log = LoggerFactory.getLogger(ResourceService.class);

    @Autowired
    private ResourceMapper resourceMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private ResourceTagMapper resourceTagMapper;
    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private RatingMapper ratingMapper;
    @Autowired
    private RecommendEngine recommendEngine;
    @Autowired
    private TagService tagService;

    public IPage<Resource> listResources(int page, int size, String keyword, Long categoryId, Long tagId) {
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Resource::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Resource::getTitle, keyword).or().like(Resource::getDescription, keyword));
        }
        if (categoryId != null) {
            List<Long> categoryIds = new ArrayList<>();
            categoryIds.add(categoryId);
            List<Category> children = categoryMapper.selectList(
                    new LambdaQueryWrapper<Category>().eq(Category::getParentId, categoryId).eq(Category::getStatus, 1));
            for (Category child : children) {
                categoryIds.add(child.getId());
            }
            wrapper.in(Resource::getCategoryId, categoryIds);
        }
        wrapper.orderByDesc(Resource::getCreatedAt);

        IPage<Resource> pageResult = resourceMapper.selectPage(new Page<>(page, size), wrapper);

        // 如果按标签过滤，需要额外处理
        if (tagId != null) {
            List<ResourceTag> rts = resourceTagMapper.selectList(
                    new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getTagId, tagId));
            List<Long> resourceIds = rts.stream().map(ResourceTag::getResourceId).toList();
            if (resourceIds.isEmpty()) {
                return new Page<>(page, size);
            }
            wrapper.in(Resource::getId, resourceIds);
            pageResult = resourceMapper.selectPage(new Page<>(page, size), wrapper);
        }

        return pageResult;
    }

    public Resource getResourceDetail(Long id, Long userId) {
        Resource resource = resourceMapper.selectDetailById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }

        // 增加浏览次数
        resource.setViewCount(resource.getViewCount() + 1);
        resourceMapper.updateById(resource);

        // 记录浏览历史
        if (userId != null) {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(userId);
            history.setResourceId(id);
            browseHistoryMapper.insert(history);
        }

        return resource;
    }

    @Transactional
    public void createResource(ResourceRequest request, Long userId, String role) {
        tagService.validateTagCount(request.getTagIds());
        Resource resource = new Resource();
        resource.setTitle(XssUtils.stripTags(request.getTitle()));
        resource.setDescription(XssUtils.stripTags(request.getDescription()));
        resource.setUrl(request.getUrl());
        resource.setCoverImage(request.getCoverImage());
        resource.setFileType(request.getFileType());
        resource.setFileSize(request.getFileSize());
        resource.setCategoryId(request.getCategoryId());
        resource.setUserId(userId);
        resource.setStatus("admin".equals(role) ? 1 : 2);
        resource.setViewCount(0);
        resource.setDownloadCount(0);
        resource.setFavoriteCount(0);
        resourceMapper.insert(resource);

        // 保存标签关联
        if (request.getTagIds() != null) {
            for (Long tagId : request.getTagIds()) {
                ResourceTag rt = new ResourceTag();
                rt.setResourceId(resource.getId());
                rt.setTagId(tagId);
                resourceTagMapper.insert(rt);
                // 更新标签使用次数
                Tag tag = tagMapper.selectById(tagId);
                if (tag != null) {
                    tag.setUseCount(tag.getUseCount() + 1);
                    tagMapper.updateById(tag);
                }
            }
        }

        log.info("创建资源: {} by user {}", resource.getTitle(), userId);
    }

    @Transactional
    public void updateResource(Long id, ResourceRequest request, Long userId, String role) {
        tagService.validateTagCount(request.getTagIds());
        Resource resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        if (!"admin".equals(role) && !resource.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权修改此资源");
        }
        resource.setTitle(XssUtils.stripTags(request.getTitle()));
        resource.setDescription(XssUtils.stripTags(request.getDescription()));
        resource.setUrl(request.getUrl());
        resource.setCoverImage(request.getCoverImage());
        resource.setFileType(request.getFileType());
        resource.setFileSize(request.getFileSize());
        resource.setCategoryId(request.getCategoryId());
        resourceMapper.updateById(resource);

        // 更新标签：先回收旧标签计数，再绑定新标签
        if (request.getTagIds() != null) {
            List<ResourceTag> oldTags = resourceTagMapper.selectList(
                    new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getResourceId, id));
            for (ResourceTag oldRt : oldTags) {
                Tag tag = tagMapper.selectById(oldRt.getTagId());
                if (tag != null && tag.getUseCount() > 0) {
                    tag.setUseCount(tag.getUseCount() - 1);
                    tagMapper.updateById(tag);
                }
            }
            resourceTagMapper.delete(
                    new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getResourceId, id));
            for (Long tagId : request.getTagIds()) {
                ResourceTag rt = new ResourceTag();
                rt.setResourceId(id);
                rt.setTagId(tagId);
                resourceTagMapper.insert(rt);
                Tag tag = tagMapper.selectById(tagId);
                if (tag != null) {
                    tag.setUseCount(tag.getUseCount() + 1);
                    tagMapper.updateById(tag);
                }
            }
        }

        log.info("更新资源: {}", resource.getTitle());
    }

    @Transactional
    public void deleteResource(Long id, Long userId, String role) {
        Resource resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException("资源不存在");
        }
        if (!"admin".equals(role) && !resource.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除此资源");
        }
        // 回收标签计数
        List<ResourceTag> oldTags = resourceTagMapper.selectList(
                new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getResourceId, id));
        for (ResourceTag oldRt : oldTags) {
            Tag tag = tagMapper.selectById(oldRt.getTagId());
            if (tag != null && tag.getUseCount() > 0) {
                tag.setUseCount(tag.getUseCount() - 1);
                tagMapper.updateById(tag);
            }
        }
        resourceMapper.deleteById(id);
        resourceTagMapper.delete(
                new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getResourceId, id));
        favoriteMapper.delete(
                new LambdaQueryWrapper<Favorite>().eq(Favorite::getResourceId, id));
        ratingMapper.delete(
                new LambdaQueryWrapper<Rating>().eq(Rating::getResourceId, id));
        browseHistoryMapper.delete(
                new LambdaQueryWrapper<BrowseHistory>().eq(BrowseHistory::getResourceId, id));
        log.info("删除资源: id={}", id);
    }

    public List<Resource> getRecommendations(Long userId) {
        return recommendEngine.recommend(userId, 8);
    }
}
