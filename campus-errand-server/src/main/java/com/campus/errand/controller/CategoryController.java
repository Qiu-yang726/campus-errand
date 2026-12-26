package com.campus.errand.controller;

import com.campus.errand.common.Result;
import com.campus.errand.entity.TaskCategory;
import com.campus.errand.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务分类接口
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<TaskCategory>> list() {
        return Result.ok(categoryService.listAll());
    }

    @PostMapping
    public Result<Void> save(@RequestBody TaskCategory category) {
        categoryService.save(category);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        categoryService.remove(id);
        return Result.ok();
    }
}
