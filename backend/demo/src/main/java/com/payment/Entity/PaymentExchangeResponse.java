package com.payment.Entity;

public class PaymentExchangeResponse {
     private String requestURL;
    private String responseURL;

    public PaymentExchangeResponse(String requestURL, String responseURL) {
        this.requestURL = requestURL;
        this.responseURL = responseURL;
    }

    public String getRequestURL() {
        return requestURL;
    }

    public String getResponseURL() {
        return responseURL;
    }
}
