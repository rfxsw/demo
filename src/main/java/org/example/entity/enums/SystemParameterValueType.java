package org.example.entity.enums;

public enum SystemParameterValueType {
    TIME("time"),
    DECIMAL("decimal"),
    STRING("string");

    private final String type;

    SystemParameterValueType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
