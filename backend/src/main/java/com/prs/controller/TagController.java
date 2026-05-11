package com.prs.controller;

import com.prs.common.Result;
import com.prs.entity.Tag;
import com.prs.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    @GetMapping
    public Result<List<Tag>> list(
            @RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return Result.success(tagService.searchTags(keyword));
        }
        return Result.success(tagService.getAllTags());
    }

    @GetMapping("/hot")
    public Result<List<Tag>> hot(
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(tagService.getHotTags(limit));
    }

    @GetMapping("/{id}")
    public Result<Tag> getById(@PathVariable Long id) {
        Tag tag = tagService.getTagById(id);
        if (tag == null) {
            return Result.error("标签不存在");
        }
        return Result.success(tag);
    }

    @PostMapping
    public Result<Tag> create(@RequestBody Tag tag) {
        tagService.createTag(tag);
        return Result.success(tag);
    }

    @PutMapping("/{id}")
    public Result<Tag> update(@PathVariable Long id, @RequestBody Tag tag) {
        tagService.updateTag(id, tag);
        return Result.success(tagService.getTagById(id));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success();
    }
}
