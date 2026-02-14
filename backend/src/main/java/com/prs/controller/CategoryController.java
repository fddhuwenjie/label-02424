package com.prs.controller;

import com.prs.common.Result;
import com.prs.entity.Category;
import com.prs.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result<List<Category>> tree() {
        return Result.success(categoryService.getCategoryTree());
    }

    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryService.getCategoryList());
    }
}
