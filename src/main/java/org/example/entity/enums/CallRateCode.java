package org.example.entity.enums;

public enum CallRateCode {
    CHINA("+86"),
    UNITED_STATES("+1"),
    OTHER_COUNTRY("other_country");

    private final String code;

    CallRateCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
