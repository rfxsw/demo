package org.example.service;

import org.example.dao.CallRateDao;
import org.example.dao.CustomerInfoDao;
import org.example.dao.CustomerMobileDao;
import org.example.dao.IdentityDiscountDao;
import org.example.dao.SystemParameterDao;
import org.example.dto.CallRateCalculateRequest;
import org.example.dto.CallRateCalculateResponse;
import org.example.entity.CallRate;
import org.example.entity.CustomerInfo;
import org.example.entity.CustomerMobile;
import org.example.entity.IdentityDiscount;
import org.example.entity.SystemParameter;
import org.example.entity.enums.CallRateCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

@Service
public class CallRateCalculateService {
    private static final String NIGHT_BENEFIT_START_TIME_KEY = "night_benefit_start_time";
    private static final String NIGHT_BENEFIT_END_TIME_KEY = "night_benefit_end_time";
    private static final String NIGHT_BENEFIT_FEE_REDUCTION_KEY = "night_benefit_fee_reduction";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Pattern COUNTRY_CODE_PATTERN = Pattern.compile("^\\+\\d+$");

    private final CustomerInfoDao customerInfoDao;
    private final CustomerMobileDao customerMobileDao;
    private final IdentityDiscountDao identityDiscountDao;
    private final CallRateDao callRateDao;
    private final SystemParameterDao systemParameterDao;

    @Autowired
    public CallRateCalculateService(CustomerInfoDao customerInfoDao,
                                    CustomerMobileDao customerMobileDao,
                                    IdentityDiscountDao identityDiscountDao,
                                    CallRateDao callRateDao,
                                    SystemParameterDao systemParameterDao) {
        this.customerInfoDao = customerInfoDao;
        this.customerMobileDao = customerMobileDao;
        this.identityDiscountDao = identityDiscountDao;
        this.callRateDao = callRateDao;
        this.systemParameterDao = systemParameterDao;
    }

    public CallRateCalculateResponse calculate(CallRateCalculateRequest request) {
        validateRequest(request);
        CustomerMobile callerMobile = getCustomerMobile(request.getCallerMobile(), "主叫手机号不存在");
        CustomerMobile calleeMobile = getCustomerMobile(request.getCalleeMobile(), "被叫手机号不存在");
        CustomerInfo caller = getCustomer(callerMobile.getCustomerId(), "主叫客户不存在");
        getCustomer(calleeMobile.getCustomerId(), "被叫客户不存在");
//获取折扣、费率
        IdentityDiscount identityDiscount = getIdentityDiscount(caller.getIdentityName());
        CallRate callRate = getCallRate(calleeMobile.getCountryCode());
//计算最终费用
        BigDecimal finalRate = callRate.getRatePerMinute().multiply(identityDiscount.getDiscountRate());
        if (isNightBenefitTime(request.getCallStartTime().toLocalTime())) {
            finalRate = finalRate.subtract(getDecimalParameterValue(NIGHT_BENEFIT_FEE_REDUCTION_KEY)).max(BigDecimal.ZERO);
        }

        CallRateCalculateResponse response = new CallRateCalculateResponse();
        response.setCallerMobile(callerMobile.getMobile());
        response.setCalleeMobile(calleeMobile.getMobile());
        response.setCallStartTime(request.getCallStartTime());
        //保留4位小数，第五位小数进位
        response.setRatePerMinute(finalRate.setScale(4, RoundingMode.HALF_UP));
        return response;
    }

    private void validateRequest(CallRateCalculateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        validateMobile(request.getCallerMobile(), "主叫手机号格式不正确");
        validateMobile(request.getCalleeMobile(), "被叫手机号格式不正确");
        if (request.getCallStartTime() == null) {
            throw new IllegalArgumentException("通话开始时间不能为空");
        }
    }
//校验手机号格式
    private void validateMobile(String mobile, String errorMessage) {
        if (mobile == null || !MOBILE_PATTERN.matcher(mobile.trim()).matches()) {
            throw new IllegalArgumentException(errorMessage + "，需为11位且1开头");
        }
    }

    private CustomerMobile getCustomerMobile(String mobile, String errorMessage) {
        CustomerMobile customerMobile = customerMobileDao.selectByMobile(mobile.trim());
        if (customerMobile == null) {
            throw new IllegalArgumentException(errorMessage + ": " + mobile);
        }
        return customerMobile;
    }

    private CustomerInfo getCustomer(Long customerId, String errorMessage) {
        CustomerInfo customer = customerInfoDao.selectById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException(errorMessage + ": " + customerId);
        }
        return customer;
    }

    private IdentityDiscount getIdentityDiscount(String identityName) {
        IdentityDiscount identityDiscount = identityDiscountDao.selectByIdentityName(identityName);
        if (identityDiscount == null) {
            throw new IllegalArgumentException("客户身份折扣不存在: " + identityName);
        }
        return identityDiscount;
    }

    private CallRate getCallRate(String countryCode) {
        CallRate callRate = callRateDao.selectByCountryCode(countryCode);
        if (callRate == null && isStandardCountryCode(countryCode)) {
            callRate = callRateDao.selectByCountryCode(CallRateCode.OTHER_COUNTRY.getCode());
        }else if(callRate == null) {
            throw new IllegalArgumentException("通话费率不存在: " + countryCode);
        }
        return callRate;
    }
  //校验国家代码,+xxx这种
    private boolean isStandardCountryCode(String countryCode) {
        return countryCode != null && COUNTRY_CODE_PATTERN.matcher(countryCode).matches();
    }

    private boolean isNightBenefitTime(LocalTime callStartTime) {
        return isBetween(callStartTime,
                getTimeParameterValue(NIGHT_BENEFIT_START_TIME_KEY),
                getTimeParameterValue(NIGHT_BENEFIT_END_TIME_KEY));
    }

    private boolean isBetween(LocalTime time, LocalTime startTime, LocalTime endTime) {
        if (time == null || startTime == null || endTime == null) {
            return false;
        }
        return !time.isBefore(startTime) && !time.isAfter(endTime);
    }

    private LocalTime getTimeParameterValue(String paramKey) {
        SystemParameter parameter = getSystemParameter(paramKey);
        checkValueType(parameter, "time");
        return LocalTime.parse(parameter.getParamValue(), TIME_FORMATTER);
    }

    private BigDecimal getDecimalParameterValue(String paramKey) {
        SystemParameter parameter = getSystemParameter(paramKey);
        checkValueType(parameter, "decimal");
        return new BigDecimal(parameter.getParamValue());
    }

    private SystemParameter getSystemParameter(String paramKey) {
        SystemParameter parameter = systemParameterDao.selectByParamKey(paramKey);
        if (parameter == null) {
            throw new IllegalArgumentException("系统参数不存在: " + paramKey);
        }
        return parameter;
    }

    private void checkValueType(SystemParameter parameter, String expectedType) {
        if (!expectedType.equals(parameter.getValueType())) {
            throw new IllegalArgumentException("系统参数类型错误: " + parameter.getParamKey());
        }
    }
}
