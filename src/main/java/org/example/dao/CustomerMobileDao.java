package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.CustomerMobile;

@Mapper
public interface CustomerMobileDao {
    @Select("SELECT mobile, country_code, customer_id, created_at, updated_at " +
            "FROM customer_mobile WHERE mobile = #{mobile}")
    CustomerMobile selectByMobile(@Param("mobile") String mobile);
}
