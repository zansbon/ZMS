package com.example.projectmanagement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.projectmanagement.entity.CustomerPerson;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerPersonMapper extends BaseMapper<CustomerPerson> {
}
