package com.prs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.prs.entity.Favorite;
import com.prs.entity.Resource;
import com.prs.mapper.FavoriteMapper;
import com.prs.mapper.ResourceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private static final Logger log = LoggerFactory.getLogger(FavoriteService.class);

    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private ResourceMapper resourceMapper;

    public IPage<Resource> getMyFavorites(Long userId, int page, int size) {
        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId));
        List<Long> resourceIds = favorites.stream().map(Favorite::getResourceId).toList();
        if (resourceIds.isEmpty()) {
            return new Page<>(page, size);
        }
        return resourceMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Resource>().in(Resource::getId, resourceIds)
                        .orderByDesc(Resource::getCreatedAt));
    }

    @Transactional
    public void addFavorite(Long userId, Long resourceId) {
        Favorite existing = favoriteMapper.selectOne(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getResourceId, resourceId));
        if (existing != null) {
            return;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setResourceId(resourceId);
        favoriteMapper.insert(favorite);

        // 更新资源收藏数
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource != null) {
            resource.setFavoriteCount(resource.getFavoriteCount() + 1);
            resourceMapper.updateById(resource);
        }
        log.info("用户{}收藏资源{}", userId, resourceId);
    }

    @Transactional
    public void removeFavorite(Long userId, Long resourceId) {
        favoriteMapper.delete(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getResourceId, resourceId));
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource != null && resource.getFavoriteCount() > 0) {
            resource.setFavoriteCount(resource.getFavoriteCount() - 1);
            resourceMapper.updateById(resource);
        }
        log.info("用户{}取消收藏资源{}", userId, resourceId);
    }

    public boolean isFavorited(Long userId, Long resourceId) {
        return favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getResourceId, resourceId)) > 0;
    }
}
