package com.prs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.prs.common.BusinessException;
import com.prs.entity.Category;
import com.prs.entity.Resource;
import com.prs.mapper.CategoryMapper;
import com.prs.mapper.ResourceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;

@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private ResourceMapper resourceMapper;

    public List<Category> getCategoryTree() {
        List<Category> all = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getStatus, 1)
                        .orderByAsc(Category::getSortOrder));
        return buildTree(all, 0L);
    }

    private List<Category> buildTree(List<Category> all, Long parentId) {
        return all.stream()
                .filter(c -> c.getParentId().equals(parentId))
                .peek(c -> c.setChildren(buildTree(all, c.getId())))
                .collect(Collectors.toList());
    }

    public List<Category> getCategoryList() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getStatus, 1)
                        .orderByAsc(Category::getSortOrder));
    }

    public List<Category> getAllCategoryList() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSortOrder));
    }

    /** 返回分类 id -> name，供管理端列表展示分类名 */
    public Map<Long, String> getCategoryIdNameMap() {
        List<Category> list = getCategoryList();
        Map<Long, String> map = new HashMap<>();
        for (Category c : list) {
            map.put(c.getId(), c.getName());
        }
        return map;
    }

    public void createCategory(Category category) {
        categoryMapper.insert(category);
        log.info("创建分类: {}", category.getName());
    }

    public void updateCategory(Long id, Category category) {
        Category existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }
        existing.setName(category.getName());
        existing.setParentId(category.getParentId());
        existing.setIcon(category.getIcon());
        existing.setSortOrder(category.getSortOrder());
        existing.setStatus(category.getStatus());
        categoryMapper.updateById(existing);
        log.info("更新分类: {}", existing.getName());
    }

    public void deleteCategory(Long id) {
        // 检查是否有子分类
        long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("该分类下有子分类，无法删除");
        }
        // 检查是否有资源使用该分类
        long resourceCount = resourceMapper.selectCount(
                new LambdaQueryWrapper<Resource>().eq(Resource::getCategoryId, id));
        if (resourceCount > 0) {
            throw new BusinessException("该分类下有资源，无法删除");
        }
        categoryMapper.deleteById(id);
        log.info("删除分类: id={}", id);
    }
}
