package com.mc.entity;

public class Response {
    private String confirmationURL;
    private String transactionId;
    private int status;
    private String receiptNo;
    private String hash;

    public Response(String confirmationURL, String transactionId, int status, String receiptNo, String hash){
        this.confirmationURL = confirmationURL;
        this.transactionId = transactionId;
        this.status = status;
        this.receiptNo = receiptNo;
        this.hash = hash;
    }
    public String getConfirmationURL(){
        return confirmationURL;
    }
    public String getTransactionId(){
        return transactionId;
    }

    public int getStatus(){
        return status;
    }

    public String getReceiptNo(){
        return receiptNo;
    }

    public String getHash(){
        return hash;
    }
}
