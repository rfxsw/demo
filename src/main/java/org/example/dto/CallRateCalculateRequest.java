package org.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class CallRateCalculateRequest {
    private String callerMobile;
    private String calleeMobile;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime callStartTime;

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
}
