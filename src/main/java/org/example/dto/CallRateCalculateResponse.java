package org.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CallRateCalculateResponse {
    private String callerMobile;
    private String calleeMobile;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime callStartTime;

    private BigDecimal ratePerMinute;

    public String getCallerMobile() {
        return callerMobile;
    }

    public void setCallerMobile(String callerMobile) {
        this.callerMobile = callerMobile;
    }

    public String getCalleeMobile() {
        return calleeMobile;
    }

    public void setCalleeMobile(String calleeMobile) {
        this.calleeMobile = calleeMobile;
    }

    public LocalDateTime getCallStartTime() {
        return callStartTime;
    }

    public void setCallStartTime(LocalDateTime callStartTime) {
        this.callStartTime = callStartTime;
    }

    public BigDecimal getRatePerMinute() {
        return ratePerMinute;
    }

    public void setRatePerMinute(BigDecimal ratePerMinute) {
        this.ratePerMinute = ratePerMinute;
    }
}
