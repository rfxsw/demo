package org.example.service;

import org.example.dao.SystemParameterDao;
import org.example.entity.SystemParameter;
import org.example.entity.enums.SystemParameterValueType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Service
public class SystemParameterService {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final SystemParameterDao systemParameterDao;

    @Autowired
    public SystemParameterService(SystemParameterDao systemParameterDao) {
        this.systemParameterDao = systemParameterDao;
    }

    public LocalTime getTimeValue(String paramKey) {
        SystemParameter parameter = getSystemParameter(paramKey);
        checkValueType(parameter, SystemParameterValueType.TIME);
        return LocalTime.parse(parameter.getParamValue(), TIME_FORMATTER);
    }

    public BigDecimal getDecimalValue(String paramKey) {
        SystemParameter parameter = getSystemParameter(paramKey);
        checkValueType(parameter, SystemParameterValueType.DECIMAL);
        return new BigDecimal(parameter.getParamValue());
    }

    private SystemParameter getSystemParameter(String paramKey) {
        SystemParameter parameter = systemParameterDao.selectByParamKey(paramKey);
        if (parameter == null) {
            throw new IllegalArgumentException("系统参数不存在: " + paramKey);
        }
        return parameter;
    }

    private void checkValueType(SystemParameter parameter, SystemParameterValueType expectedType) {
        if (!expectedType.getType().equals(parameter.getValueType())) {
            throw new IllegalArgumentException("系统参数类型错误: " + parameter.getParamKey());
        }
    }
}
