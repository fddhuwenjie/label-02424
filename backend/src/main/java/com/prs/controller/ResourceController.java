package com.prs.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.prs.common.Result;
import com.prs.dto.ResourceRequest;
import com.prs.entity.Resource;
import com.prs.service.LogService;
import com.prs.service.ResourceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;
    @Autowired
    private LogService logService;

    @GetMapping
    public Result<IPage<Resource>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId) {
        return Result.success(resourceService.listResources(page, size, keyword, categoryId, tagId));
    }

    @GetMapping("/{id:\\d+}")
    public Result<Resource> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(resourceService.getResourceDetail(id, userId));
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody ResourceRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        String role = (String) request.getAttribute("role");
        resourceService.createResource(req, userId, role);
        logService.recordLog(userId, username, "创建资源: " + req.getTitle(),
                "POST /api/resources", req.getTitle(), request.getRemoteAddr());
        return Result.success();
    }

    @PutMapping("/{id:\\d+}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody ResourceRequest req,
                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        String role = (String) request.getAttribute("role");
        resourceService.updateResource(id, req, userId, role);
        logService.recordLog(userId, username, "更新资源: " + req.getTitle(),
                "PUT /api/resources/" + id, req.getTitle(), request.getRemoteAddr());
        return Result.success();
    }

    @DeleteMapping("/{id:\\d+}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        String role = (String) request.getAttribute("role");
        resourceService.deleteResource(id, userId, role);
        logService.recordLog(userId, username, "删除资源: id=" + id,
                "DELETE /api/resources/" + id, String.valueOf(id), request.getRemoteAddr());
        return Result.success();
    }

    @GetMapping("/recommend")
    public Result<List<Resource>> recommend(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(resourceService.getRecommendations(userId));
    }
}
