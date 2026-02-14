package com.prs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.prs.entity.BrowseHistory;
import com.prs.entity.Favorite;
import com.prs.entity.Resource;
import com.prs.entity.User;
import com.prs.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ResourceMapper resourceMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalResources", resourceMapper.selectCount(
                new LambdaQueryWrapper<Resource>().eq(Resource::getStatus, 1)));
        stats.put("totalFavorites", favoriteMapper.selectCount(null));

        // 今日浏览量
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long todayViews = browseHistoryMapper.selectCount(
                new LambdaQueryWrapper<BrowseHistory>().ge(BrowseHistory::getCreatedAt, todayStart));
        stats.put("todayViews", todayViews);

        return stats;
    }

    public Map<String, Object> getTrends() {
        Map<String, Object> trends = new HashMap<>();
        trends.put("resourceTrends", resourceMapper.selectDailyTrends());
        trends.put("viewTrends", resourceMapper.selectViewTrends());
        return trends;
    }
}
