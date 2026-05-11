package com.prs.service.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.prs.config.RecommendProperties;
import com.prs.entity.Resource;
import com.prs.entity.ResourceTag;
import com.prs.entity.Tag;
import com.prs.mapper.BrowseHistoryMapper;
import com.prs.mapper.ResourceMapper;
import com.prs.mapper.ResourceTagMapper;
import com.prs.mapper.TagMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class BrowseHistoryStrategy implements RecommendStrategy {

    private static final Logger log = LoggerFactory.getLogger(BrowseHistoryStrategy.class);

    private final ResourceMapper resourceMapper;
    private final BrowseHistoryMapper browseHistoryMapper;
    private final ResourceTagMapper resourceTagMapper;
    private final TagMapper tagMapper;
    private final RecommendProperties recommendProperties;

    public BrowseHistoryStrategy(ResourceMapper resourceMapper,
                                  BrowseHistoryMapper browseHistoryMapper,
                                  ResourceTagMapper resourceTagMapper,
                                  TagMapper tagMapper,
                                  RecommendProperties recommendProperties) {
        this.resourceMapper = resourceMapper;
        this.browseHistoryMapper = browseHistoryMapper;
        this.resourceTagMapper = resourceTagMapper;
        this.tagMapper = tagMapper;
        this.recommendProperties = recommendProperties;
    }

    @Override
    public List<Resource> recommend(Long userId, int limit) {
        if (userId == null) {
            return Collections.emptyList();
        }

        List<Long> recentResourceIds = browseHistoryMapper.selectRecentResourceIds(userId, 20);
        if (recentResourceIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Resource> browsedResources = resourceMapper.selectBatchIds(recentResourceIds);
        if (browsedResources.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Integer> categoryCount = new HashMap<>();
        Map<Long, Integer> tagCount = new HashMap<>();

        for (Resource r : browsedResources) {
            if (r.getCategoryId() != null) {
                categoryCount.merge(r.getCategoryId(), 1, Integer::sum);
            }
        }

        List<ResourceTag> browsedResourceTags = resourceTagMapper.selectList(
                new LambdaQueryWrapper<ResourceTag>().in(ResourceTag::getResourceId, recentResourceIds));
        for (ResourceTag rt : browsedResourceTags) {
            tagCount.merge(rt.getTagId(), 1, Integer::sum);
        }

        log.debug("用户 {} 浏览历史分析: 分类统计={}, 标签统计={}", userId, categoryCount, tagCount);

        List<Long> categoryIds = new ArrayList<>(categoryCount.keySet());
        List<Long> tagIds = new ArrayList<>(tagCount.keySet());

        List<Resource> candidates;
        if (!categoryIds.isEmpty() || !tagIds.isEmpty()) {
            candidates = resourceMapper.selectList(
                    new LambdaQueryWrapper<Resource>()
                            .eq(Resource::getStatus, 1)
                            .notIn(Resource::getId, recentResourceIds)
                            .last("LIMIT 100"));
        } else {
            candidates = resourceMapper.selectList(
                    new LambdaQueryWrapper<Resource>()
                            .eq(Resource::getStatus, 1)
                            .notIn(Resource::getId, recentResourceIds)
                            .orderByDesc(Resource::getAvgRating)
                            .last("LIMIT " + limit));
            return candidates;
        }

        if (candidates.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> candidateIds = candidates.stream().map(Resource::getId).collect(Collectors.toList());
        List<ResourceTag> candidateTags = resourceTagMapper.selectList(
                new LambdaQueryWrapper<ResourceTag>().in(ResourceTag::getResourceId, candidateIds));

        Map<Long, List<Long>> resourceTagMap = new HashMap<>();
        for (ResourceTag rt : candidateTags) {
            resourceTagMap.computeIfAbsent(rt.getResourceId(), k -> new ArrayList<>()).add(rt.getTagId());
        }

        double tagWeight = recommendProperties.getTagWeight();
        double categoryWeight = recommendProperties.getCategoryWeight();
        double ratingWeight = recommendProperties.getRatingWeight();

        log.debug("推荐权重配置: tagWeight={}, categoryWeight={}, ratingWeight={}",
                tagWeight, categoryWeight, ratingWeight);

        List<ScoredResource> scored = new ArrayList<>();
        for (Resource r : candidates) {
            double score = 0.0;

            if (r.getCategoryId() != null && categoryCount.containsKey(r.getCategoryId())) {
                score += categoryCount.get(r.getCategoryId()) * categoryWeight;
            }

            List<Long> rTags = resourceTagMap.getOrDefault(r.getId(), Collections.emptyList());
            for (Long tagId : rTags) {
                if (tagCount.containsKey(tagId)) {
                    score += tagCount.get(tagId) * tagWeight;
                }
            }

            BigDecimal avgRating = r.getAvgRating();
            if (avgRating != null) {
                score += avgRating.doubleValue() * ratingWeight;
            }

            scored.add(new ScoredResource(r, score));
        }

        scored.sort((a, b) -> Double.compare(b.score, a.score));

        return scored.stream()
                .limit(limit)
                .map(sr -> sr.resource)
                .collect(Collectors.toList());
    }

    @Override
    public String strategyName() {
        return "BrowseHistory";
    }

    private static class ScoredResource {
        Resource resource;
        double score;

        ScoredResource(Resource resource, double score) {
            this.resource = resource;
            this.score = score;
        }
    }
}
