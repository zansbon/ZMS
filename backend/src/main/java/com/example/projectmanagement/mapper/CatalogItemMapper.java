package com.example.projectmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.projectmanagement.entity.CatalogItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CatalogItemMapper extends BaseMapper<CatalogItem> {
}
