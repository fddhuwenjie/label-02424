package com.prs.service.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.prs.entity.Resource;
import com.prs.mapper.BrowseHistoryMapper;
import com.prs.mapper.ResourceMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class BrowseHistoryStrategy implements RecommendStrategy {

    private final ResourceMapper resourceMapper;
    private final BrowseHistoryMapper browseHistoryMapper;

    public BrowseHistoryStrategy(ResourceMapper resourceMapper, BrowseHistoryMapper browseHistoryMapper) {
        this.resourceMapper = resourceMapper;
        this.browseHistoryMapper = browseHistoryMapper;
    }

    @Override
    public List<Resource> recommend(Long userId, int limit) {
        if (userId == null) {
            return Collections.emptyList();
        }

        List<Long> recentResourceIds = browseHistoryMapper.selectRecentResourceIds(userId, 10);
        if (recentResourceIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Resource> browsedResources = resourceMapper.selectBatchIds(recentResourceIds);
        List<Long> categoryIds = browsedResources.stream()
                .map(Resource::getCategoryId)
                .distinct()
                .toList();

        return resourceMapper.selectList(
                new LambdaQueryWrapper<Resource>()
                        .eq(Resource::getStatus, 1)
                        .in(Resource::getCategoryId, categoryIds)
                        .notIn(Resource::getId, recentResourceIds)
                        .orderByDesc(Resource::getAvgRating)
                        .last("LIMIT " + limit));
    }

    @Override
    public String strategyName() {
        return "BrowseHistory";
    }
}
