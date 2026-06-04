package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.CallRate;

@Mapper
public interface CallRateDao {
    @Select("SELECT country_code, country_name, rate_per_minute, created_at, updated_at " +
            "FROM call_rate WHERE country_name = #{countryName}")
    CallRate selectByCountryName(@Param("countryName") String countryName);

    @Select("SELECT country_code, country_name, rate_per_minute, created_at, updated_at " +
            "FROM call_rate WHERE country_code = #{countryCode}")
    CallRate selectByCountryCode(@Param("countryCode") String countryCode);
}
