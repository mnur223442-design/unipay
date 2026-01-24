package com.unipay.model;

import java.math.BigDecimal;

public class Payment {
    private int id;
    private int studentId;
    private int merchantId;
    private BigDecimal amount;
    private String status;
    private String referenceCode;
    private String purpose;
    private String paymentMethod;
    private boolean limitOverride;
    private String overrideReason;

    public Payment() {
    }

    public Payment(int studentId, int merchantId, BigDecimal amount, String status, String referenceCode,
                   String purpose, String paymentMethod, boolean limitOverride, String overrideReason) {
        this.studentId = studentId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.status = status;
        this.referenceCode = referenceCode;
        this.purpose = purpose;
        this.paymentMethod = paymentMethod;
        this.limitOverride = limitOverride;
        this.overrideReason = overrideReason;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(int merchantId) {
        this.merchantId = merchantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public boolean isLimitOverride() {
        return limitOverride;
    }

    public void setLimitOverride(boolean limitOverride) {
        this.limitOverride = limitOverride;
    }

    public String getOverrideReason() {
        return overrideReason;
    }

    public void setOverrideReason(String overrideReason) {
        this.overrideReason = overrideReason;
    }
}
