package com.prs.controller;

import com.prs.common.Result;
import com.prs.common.XssUtils;
import com.prs.entity.Rating;
import com.prs.service.RatingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @PostMapping
    public Result<?> rate(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long resourceId = Long.valueOf(body.get("resourceId").toString());
        Integer score = Integer.valueOf(body.get("score").toString());
        String comment = body.get("comment") != null ? XssUtils.stripTags(body.get("comment").toString()) : "";
        ratingService.rateResource(userId, resourceId, score, comment);
        return Result.success();
    }

    @GetMapping("/resource/{resourceId}")
    public Result<List<Rating>> getResourceRatings(@PathVariable Long resourceId) {
        return Result.success(ratingService.getResourceRatings(resourceId));
    }
}
