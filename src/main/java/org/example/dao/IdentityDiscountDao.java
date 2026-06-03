package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.IdentityDiscount;

@Mapper
public interface IdentityDiscountDao {
    @Select("SELECT identity_id, identity_name, discount_rate, created_at, updated_at " +
            "FROM identity_discount WHERE identity_name = #{identityName}")
    IdentityDiscount selectByIdentityName(@Param("identityName") String identityName);
}
