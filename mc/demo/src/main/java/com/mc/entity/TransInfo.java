package com.mc.entity;

public class TransInfo {
    //confirmationURL,transactionId,amount,serviceId,userID,eservice,appNo
    private String confirmationURL;
    private String transactionId;
    private double amount;
    private String serviceId;
    private String userID;
    private String language;
    private String eservice;
    private String appNo;
    private String hashValue;

    public TransInfo(String confirmationURL, String transactionId, double amount, String serviceId, String userID,
        String language, String eservice, String appNo, String hashValue
    ){
        this.confirmationURL = confirmationURL;
        this.transactionId = transactionId;
        this.amount = amount;
        this.serviceId = serviceId;
        this.userID = userID;
        this.language = language;
        this.eservice = eservice;
        this.appNo = appNo;
        this.hashValue = hashValue;
    }
    public String getConfirmationURL() { return confirmationURL; }
    public String getTransactionId() { return transactionId; }
    public double getAmount() { return amount; }
    public String getServiceId() { return serviceId; }
    public String getUserId() { return userID; }
    public String getLanguage() { return language; }
    public String getEservice() { return eservice; }
    public String getAppNo() { return appNo; }
    public String hashValue() { return hashValue; }
}
