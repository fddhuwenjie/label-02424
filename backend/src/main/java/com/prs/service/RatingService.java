package com.prs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.prs.common.BusinessException;
import com.prs.entity.Rating;
import com.prs.entity.Resource;
import com.prs.mapper.RatingMapper;
import com.prs.mapper.ResourceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class RatingService {

    private static final Logger log = LoggerFactory.getLogger(RatingService.class);

    @Autowired
    private RatingMapper ratingMapper;
    @Autowired
    private ResourceMapper resourceMapper;

    @Transactional
    public void rateResource(Long userId, Long resourceId, Integer score, String comment) {
        if (score < 1 || score > 5) {
            throw new BusinessException("评分必须在1-5之间");
        }

        // 检查是否已评分
        Rating existing = ratingMapper.selectOne(
                new LambdaQueryWrapper<Rating>()
                        .eq(Rating::getUserId, userId)
                        .eq(Rating::getResourceId, resourceId));
        if (existing != null) {
            existing.setScore(score);
            existing.setComment(comment);
            ratingMapper.updateById(existing);
        } else {
            Rating rating = new Rating();
            rating.setUserId(userId);
            rating.setResourceId(resourceId);
            rating.setScore(score);
            rating.setComment(comment);
            ratingMapper.insert(rating);
        }

        // 更新资源平均评分
        updateAvgRating(resourceId);
        log.info("用户{}给资源{}评分: {}", userId, resourceId, score);
    }

    private void updateAvgRating(Long resourceId) {
        List<Rating> ratings = ratingMapper.selectList(
                new LambdaQueryWrapper<Rating>().eq(Rating::getResourceId, resourceId));
        if (!ratings.isEmpty()) {
            double avg = ratings.stream().mapToInt(Rating::getScore).average().orElse(0);
            Resource resource = resourceMapper.selectById(resourceId);
            if (resource != null) {
                resource.setAvgRating(BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP));
                resourceMapper.updateById(resource);
            }
        }
    }

    public List<Rating> getResourceRatings(Long resourceId) {
        return ratingMapper.selectByResourceId(resourceId);
    }
}
