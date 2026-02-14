package com.prs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.prs.common.Result;
import com.prs.entity.Resource;
import com.prs.service.FavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping
    public Result<IPage<Resource>> myFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(favoriteService.getMyFavorites(userId, page, size));
    }

    @PostMapping("/{resourceId}")
    public Result<?> add(@PathVariable Long resourceId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.addFavorite(userId, resourceId);
        return Result.success();
    }

    @DeleteMapping("/{resourceId}")
    public Result<?> remove(@PathVariable Long resourceId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.removeFavorite(userId, resourceId);
        return Result.success();
    }

    @GetMapping("/check/{resourceId}")
    public Result<Boolean> check(@PathVariable Long resourceId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(favoriteService.isFavorited(userId, resourceId));
    }
}
