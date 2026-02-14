package com.prs.service.recommend;

import com.prs.entity.Resource;
import com.prs.mapper.ResourceMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PopularityStrategy implements RecommendStrategy {

    private final ResourceMapper resourceMapper;

    public PopularityStrategy(ResourceMapper resourceMapper) {
        this.resourceMapper = resourceMapper;
    }

    @Override
    public List<Resource> recommend(Long userId, int limit) {
        return resourceMapper.selectByPopularity(limit);
    }

    @Override
    public String strategyName() {
        return "Popularity";
    }
}
