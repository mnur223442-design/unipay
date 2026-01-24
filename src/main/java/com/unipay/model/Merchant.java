package com.unipay.model;

public class Merchant {
    private int id;
    private int userId;
    private String merchantName;
    private String merchantType;

    public Merchant() {
    }

    public Merchant(int userId, String merchantName, String merchantType) {
        this.userId = userId;
        this.merchantName = merchantName;
        this.merchantType = merchantType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public String getMerchantType() {
        return merchantType;
    }

    public void setMerchantType(String merchantType) {
        this.merchantType = merchantType;
    }
}
