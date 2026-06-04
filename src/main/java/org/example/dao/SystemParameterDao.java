package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.SystemParameter;

@Mapper
public interface SystemParameterDao {
    @Select("SELECT param_key, param_name, param_value, value_type, description, created_at, updated_at " +
            "FROM system_parameter WHERE param_name = #{paramName}")
    SystemParameter selectByParamName(@Param("paramName") String paramName);

    @Select("SELECT param_key, param_name, param_value, value_type, description, created_at, updated_at " +
            "FROM system_parameter WHERE param_key = #{paramKey}")
    SystemParameter selectByParamKey(@Param("paramKey") String paramKey);
}
