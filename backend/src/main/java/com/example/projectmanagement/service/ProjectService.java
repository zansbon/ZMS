package com.example.projectmanagement.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.projectmanagement.entity.Project;
import com.example.projectmanagement.mapper.ProjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    @Autowired
    private ProjectMapper projectMapper;

    public Page<Project> listPage(int current, int size, String keyword) {
        Page<Project> page = new Page<>(current, size);
        QueryWrapper<Project> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("project_name", keyword)
                    .or().like("project_code", keyword)
                    .or().like("manager_name", keyword));
        }
        wrapper.orderByDesc("create_time");
        return projectMapper.selectPage(page, wrapper);
    }

    public List<Project> listAll() {
        QueryWrapper<Project> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("create_time");
        return projectMapper.selectList(wrapper);
    }

    public Project getById(Long id) {
        return projectMapper.selectById(id);
    }

    public boolean save(Project project) {
        project.setCreateTime(java.time.LocalDateTime.now());
        project.setUpdateTime(java.time.LocalDateTime.now());
        project.setDeleted(0);
        return projectMapper.insert(project) > 0;
    }

    public boolean update(Project project) {
        project.setUpdateTime(java.time.LocalDateTime.now());
        return projectMapper.updateById(project) > 0;
    }

    public boolean delete(Long id) {
        Project project = new Project();
        project.setId(id);
        project.setDeleted(1);
        project.setUpdateTime(java.time.LocalDateTime.now());
        return projectMapper.updateById(project) > 0;
    }
}
