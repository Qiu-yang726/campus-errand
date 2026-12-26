package com.campus.errand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.errand.entity.TaskCategory;
import com.campus.errand.mapper.TaskCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 任务分类服务
 */
@Service
public class CategoryService {

    @Autowired
    private TaskCategoryMapper categoryMapper;

    public List<TaskCategory> listAll() {
        return categoryMapper.selectList(new LambdaQueryWrapper<TaskCategory>()
                .eq(TaskCategory::getStatus, 1)
                .orderByAsc(TaskCategory::getSortOrder));
    }

    public void save(TaskCategory category) {
        if (category.getId() == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
    }

    public void remove(Long id) {
        categoryMapper.deleteById(id);
    }
}
