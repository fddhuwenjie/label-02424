package com.prs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.prs.common.Result;
import com.prs.entity.Tag;
import com.prs.mapper.TagMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagMapper tagMapper;

    @GetMapping
    public Result<List<Tag>> list() {
        return Result.success(tagMapper.selectList(
                new LambdaQueryWrapper<Tag>().orderByDesc(Tag::getUseCount)));
    }

    @GetMapping("/hot")
    public Result<List<Tag>> hot() {
        return Result.success(tagMapper.selectList(
                new LambdaQueryWrapper<Tag>()
                        .orderByDesc(Tag::getUseCount)
                        .last("LIMIT 10")));
    }
}
