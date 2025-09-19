package com.MigrantHealth.Backend.dto;

public class OtpRequest {
    private String mobile;
    private String aadhaar;

    public OtpRequest() {}

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAadhaar() {
        return aadhaar;
    }

    public void setAadhaar(String aadhaar) {
        this.aadhaar = aadhaar;
    }
}
