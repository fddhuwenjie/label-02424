package com.prs.service.recommend;

import com.prs.entity.Resource;

import java.util.List;

public interface RecommendStrategy {
    List<Resource> recommend(Long userId, int limit);

    String strategyName();
}
