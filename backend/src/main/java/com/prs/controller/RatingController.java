package com.prs.controller;

import com.prs.common.Result;
import com.prs.common.XssUtils;
import com.prs.dto.RatingRequest;
import com.prs.entity.Rating;
import com.prs.service.RatingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @PostMapping
    public Result<?> rate(@Valid @RequestBody RatingRequest body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String comment = body.getComment() != null ? XssUtils.stripTags(body.getComment()) : "";
        ratingService.rateResource(userId, body.getResourceId(), body.getScore(), comment);
        return Result.success();
    }

    @GetMapping("/resource/{resourceId}")
    public Result<List<Rating>> getResourceRatings(@PathVariable Long resourceId) {
        return Result.success(ratingService.getResourceRatings(resourceId));
    }
}
