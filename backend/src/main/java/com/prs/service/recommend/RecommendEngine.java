package com.prs.service.recommend;

import com.prs.entity.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecommendEngine {

    private static final int DEFAULT_LIMIT = 8;

    private final List<RecommendStrategy> strategies;

    public RecommendEngine(List<RecommendStrategy> strategies) {
        this.strategies = strategies;
    }

    public List<Resource> recommend(Long userId, int limit) {
        if (limit <= 0) {
            limit = DEFAULT_LIMIT;
        }

        RecommendStrategy primaryStrategy = userId != null ? findStrategy(BrowseHistoryStrategy.class) : findStrategy(PopularityStrategy.class);
        RecommendStrategy fallbackStrategy = findStrategy(PopularityStrategy.class);

        List<Resource> result = new ArrayList<>();
        if (primaryStrategy != null) {
            result = new ArrayList<>(primaryStrategy.recommend(userId, limit));
        }

        if (result.size() < limit && fallbackStrategy != null) {
            Set<Long> existingIds = result.stream().map(Resource::getId).collect(Collectors.toSet());
            int need = limit - result.size();
            List<Resource> supplement = fallbackStrategy.recommend(userId, need + 20);
            for (Resource r : supplement) {
                if (!existingIds.contains(r.getId()) && result.size() < limit) {
                    result.add(r);
                    existingIds.add(r.getId());
                }
            }
        }

        return result;
    }

    private <T extends RecommendStrategy> T findStrategy(Class<T> clazz) {
        for (RecommendStrategy s : strategies) {
            if (clazz.isInstance(s)) {
                return clazz.cast(s);
            }
        }
        return null;
    }
}
