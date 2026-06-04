package org.example.service;

import org.example.Main;
import org.example.dto.CallRateCalculateRequest;
import org.example.dto.CallRateCalculateResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = Main.class)
class CallRateCalculateServiceTest {

    @Autowired
    private CallRateCalculateService callRateCalculateService;

    @Test
    void shouldCalculateNormalCustomerChinaDaytimeRate() {
        // 入参：主叫 13800138000（customer_id=1，normal），被叫 13700137000（+86），通话时间 2024-01-01 10:00:00
        // 预期：基础费率 0.1000 元/分钟 * normal 折扣 1.0000 = 0.1000 元/分钟，非夜间不减免
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13800138000", "13700137000", "2024-01-01T10:00:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13800138000");
        assertThat(response.getCalleeMobile()).isEqualTo("13700137000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-01T10:00:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.1000"));
    }

    @Test
    void shouldCalculateVipCustomerChinaDaytimeRate() {
        // 入参：主叫 13900139000（customer_id=2，vip），被叫 13700137000（+86），通话时间 2024-01-01 10:00:00
        // 预期：基础费率 0.1000 元/分钟 * vip 折扣 0.9000 = 0.0900 元/分钟，非夜间不减免
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13900139000", "13700137000", "2024-01-01T10:00:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13900139000");
        assertThat(response.getCalleeMobile()).isEqualTo("13700137000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-01T10:00:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.0900"));
    }

    @Test
    void shouldCalculateNormalCustomerChinaNightRate() {
        // 入参：主叫 13800138000（customer_id=1，normal），被叫 13700137000（+86），通话时间 2024-01-01 23:30:00
        // 预期：基础费率 0.1000 元/分钟 * normal 折扣 1.0000 - 夜间减免 0.0200 = 0.0800 元/分钟
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13800138000", "13700137000", "2024-01-01T23:30:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13800138000");
        assertThat(response.getCalleeMobile()).isEqualTo("13700137000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-01T23:30:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.0800"));
    }

    @Test
    void shouldCalculateVipCustomerChinaNightRate() {
        // 入参：主叫 13900139000（customer_id=2，vip），被叫 13700137000（+86），通话时间 2024-01-02 01:30:00
        // 预期：基础费率 0.1000 元/分钟 * vip 折扣 0.9000 - 夜间减免 0.0200 = 0.0700 元/分钟
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13900139000", "13700137000", "2024-01-02T01:30:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13900139000");
        assertThat(response.getCalleeMobile()).isEqualTo("13700137000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-02T01:30:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.0700"));
    }

    @Test
    void shouldCalculateNormalCustomerUnitedStatesDaytimeRate() {
        // 入参：主叫 13800138000（customer_id=1，normal），被叫 13600136000（+1），通话时间 2024-01-01 10:00:00
        // 预期：美国基础费率 0.0500 元/分钟 * normal 折扣 1.0000 = 0.0500 元/分钟，非夜间不减免
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13800138000", "13600136000", "2024-01-01T10:00:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13800138000");
        assertThat(response.getCalleeMobile()).isEqualTo("13600136000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-01T10:00:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.0500"));
    }

    @Test
    void shouldCalculateVipCustomerUnitedStatesNightRate() {
        // 入参：主叫 13900139000（customer_id=2，vip），被叫 13600136000（+1），通话时间 2024-01-02 01:30:00
        // 预期：美国基础费率 0.0500 元/分钟 * vip 折扣 0.9000 - 夜间减免 0.0200 = 0.0250 元/分钟
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13900139000", "13600136000", "2024-01-02T01:30:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13900139000");
        assertThat(response.getCalleeMobile()).isEqualTo("13600136000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-02T01:30:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.0250"));
    }

    @Test
    void shouldCalculateNormalCustomerOtherCountryDaytimeRate() {
        // 入参：主叫 13800138000（customer_id=1，normal），被叫 13500135000（+999，未单独配置费率），通话时间 2024-01-01 10:00:00
        // 预期：其他国家兜底费率 0.5000 元/分钟 * normal 折扣 1.0000 = 0.5000 元/分钟，非夜间不减免
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13800138000", "13500135000", "2024-01-01T10:00:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13800138000");
        assertThat(response.getCalleeMobile()).isEqualTo("13500135000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-01T10:00:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.5000"));
    }

    @Test
    void shouldCalculateVipCustomerOtherCountryNightRate() {
        // 入参：主叫 13900139000（customer_id=2，vip），被叫 13500135000（+999，未单独配置费率），通话时间 2024-01-02 01:30:00
        // 预期：其他国家兜底费率 0.5000 元/分钟 * vip 折扣 0.9000 - 夜间减免 0.0200 = 0.4300 元/分钟
        CallRateCalculateResponse response = callRateCalculateService.calculate(
                request("13900139000", "13500135000", "2024-01-02T01:30:00"));

        assertThat(response.getCallerMobile()).isEqualTo("13900139000");
        assertThat(response.getCalleeMobile()).isEqualTo("13500135000");
        assertThat(response.getCallStartTime()).isEqualTo(LocalDateTime.parse("2024-01-02T01:30:00"));
        assertThat(response.getRatePerMinute()).isEqualByComparingTo(new BigDecimal("0.4300"));
    }

    private CallRateCalculateRequest request(String callerMobile, String calleeMobile, String callStartTime) {
        CallRateCalculateRequest request = new CallRateCalculateRequest();
        request.setCallerMobile(callerMobile);
        request.setCalleeMobile(calleeMobile);
        request.setCallStartTime(LocalDateTime.parse(callStartTime));
        return request;
    }
}
