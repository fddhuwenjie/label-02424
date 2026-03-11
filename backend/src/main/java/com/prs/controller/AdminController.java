package com.prs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.prs.common.BusinessException;
import com.prs.common.Result;
import com.prs.entity.Category;
import com.prs.entity.OperationLog;
import com.prs.entity.Resource;
import com.prs.entity.User;
import java.util.List;
import com.prs.mapper.ResourceMapper;
import com.prs.mapper.UserMapper;
import com.prs.service.CategoryService;
import com.prs.service.DashboardService;
import com.prs.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ResourceMapper resourceMapper;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private DashboardService dashboardService;
    @Autowired
    private LogService logService;

    // ===== 用户管理 =====

    @GetMapping("/users")
    public Result<IPage<User>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        checkAdmin();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        IPage<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }

    @PutMapping("/users/{id}/status")
    public Result<?> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                       HttpServletRequest request) {
        checkAdmin();
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        user.setStatus(body.get("status"));
        userMapper.updateById(user);
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        logService.recordLog(userId, username, "更新用户状态: " + user.getUsername(),
                "PUT /api/admin/users/" + id + "/status", body.toString(), request.getRemoteAddr());
        return Result.success();
    }

    // ===== 资源管理 =====

    @GetMapping("/resources")
    public Result<IPage<Resource>> listResources(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        checkAdmin();
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Resource::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(Resource::getStatus, status);
        }
        wrapper.orderByDesc(Resource::getCreatedAt);
        IPage<Resource> pageResult = resourceMapper.selectPage(new Page<>(page, size), wrapper);
        Map<Long, String> categoryMap = categoryService.getCategoryIdNameMap();
        for (Resource r : pageResult.getRecords()) {
            if (r.getCategoryId() != null) {
                r.setCategoryName(categoryMap.get(r.getCategoryId()));
            }
        }
        return Result.success(pageResult);
    }

    @PutMapping("/resources/{id}/status")
    public Result<?> toggleResourceStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                           HttpServletRequest request) {
        checkAdmin();
        Resource resource = resourceMapper.selectById(id);
        if (resource == null) throw new BusinessException("资源不存在");
        resource.setStatus(body.get("status"));
        resourceMapper.updateById(resource);
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        logService.recordLog(userId, username, "更新资源状态: " + resource.getTitle(),
                "PUT /api/admin/resources/" + id + "/status", body.toString(), request.getRemoteAddr());
        return Result.success();
    }

    // ===== 分类管理 =====

    @GetMapping("/categories")
    public Result<List<Category>> listAllCategories() {
        checkAdmin();
        return Result.success(categoryService.getAllCategoryList());
    }

    @PostMapping("/categories")
    public Result<?> createCategory(@RequestBody Category category, HttpServletRequest request) {
        checkAdmin();
        categoryService.createCategory(category);
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        logService.recordLog(userId, username, "创建分类: " + category.getName(),
                "POST /api/admin/categories", category.getName(), request.getRemoteAddr());
        return Result.success();
    }

    @PutMapping("/categories/{id}")
    public Result<?> updateCategory(@PathVariable Long id, @RequestBody Category category,
                                     HttpServletRequest request) {
        checkAdmin();
        categoryService.updateCategory(id, category);
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        logService.recordLog(userId, username, "更新分类: " + category.getName(),
                "PUT /api/admin/categories/" + id, category.getName(), request.getRemoteAddr());
        return Result.success();
    }

    @DeleteMapping("/categories/{id}")
    public Result<?> deleteCategory(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin();
        categoryService.deleteCategory(id);
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        logService.recordLog(userId, username, "删除分类: id=" + id,
                "DELETE /api/admin/categories/" + id, String.valueOf(id), request.getRemoteAddr());
        return Result.success();
    }

    // ===== 仪表盘 =====

    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> stats() {
        checkAdmin();
        return Result.success(dashboardService.getStats());
    }

    @GetMapping("/dashboard/trends")
    public Result<Map<String, Object>> trends() {
        checkAdmin();
        return Result.success(dashboardService.getTrends());
    }

    // ===== 操作日志 =====

    @GetMapping("/logs")
    public Result<IPage<OperationLog>> logs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        checkAdmin();
        return Result.success(logService.getLogs(page, size, keyword));
    }

    // ===== 资源审核 =====

    @PutMapping("/resources/{id}/approve")
    public Result<?> approveResource(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin();
        Resource resource = resourceMapper.selectById(id);
        if (resource == null) throw new BusinessException("资源不存在");
        resource.setStatus(1);
        resourceMapper.updateById(resource);
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        logService.recordLog(userId, username, "审核通过资源: " + resource.getTitle(),
                "PUT /api/admin/resources/" + id + "/approve", "", request.getRemoteAddr());
        return Result.success();
    }

    @PutMapping("/resources/{id}/reject")
    public Result<?> rejectResource(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin();
        Resource resource = resourceMapper.selectById(id);
        if (resource == null) throw new BusinessException("资源不存在");
        resource.setStatus(0);
        resourceMapper.updateById(resource);
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        logService.recordLog(userId, username, "审核拒绝资源: " + resource.getTitle(),
                "PUT /api/admin/resources/" + id + "/reject", "", request.getRemoteAddr());
        return Result.success();
    }

    private void checkAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"admin".equals(role)) {
            throw new BusinessException(403, "权限不足，需要管理员身份");
        }
    }

    private void checkAdmin() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            checkAdmin(attrs.getRequest());
        }
    }
}
