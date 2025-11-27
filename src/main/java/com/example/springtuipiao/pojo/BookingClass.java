package com.example.springtuipiao.pojo;

/**
 * 舱位等级枚举
 */
public enum BookingClass {
    ECONOMY("经济舱"),
    PREMIUM_ECONOMY("超级经济舱"),
    BUSINESS("商务舱"),
    FIRST("头等舱");

    private final String description;

    BookingClass(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}