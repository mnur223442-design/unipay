package com.unipay.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class StudentLimit {
    private final BigDecimal dailyLimit;
    private final BigDecimal maxPerTransaction;
    private final BigDecimal monthlyLimit;
    private final BigDecimal creditLimit;
    private final boolean allowEmergencyOverride;
    private final boolean overrideLocked;

    public StudentLimit(BigDecimal dailyLimit, BigDecimal maxPerTransaction, BigDecimal monthlyLimit,
                        BigDecimal creditLimit, boolean allowEmergencyOverride, boolean overrideLocked) {
        this.dailyLimit = dailyLimit;
        this.maxPerTransaction = maxPerTransaction;
        this.monthlyLimit = monthlyLimit;
        this.creditLimit = creditLimit;
        this.allowEmergencyOverride = allowEmergencyOverride;
        this.overrideLocked = overrideLocked;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }

    public BigDecimal getMaxPerTransaction() {
        return maxPerTransaction;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public boolean isAllowEmergencyOverride() {
        return allowEmergencyOverride;
    }

    public boolean isOverrideLocked() {
        return overrideLocked;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("dailyLimit", dailyLimit);
        map.put("maxPerTransaction", maxPerTransaction);
        map.put("monthlyLimit", monthlyLimit);
        map.put("creditLimit", creditLimit);
        map.put("allowEmergencyOverride", allowEmergencyOverride);
        map.put("overrideLocked", overrideLocked);
        return map;
    }
}
