package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.CustomerInfo;

@Mapper
public interface CustomerInfoDao {
    @Select("SELECT id, name, mobile, identity_id, identity_name, created_at, updated_at " +
            "FROM customer_info WHERE id = #{id}")
    CustomerInfo selectById(@Param("id") Long id);
}
