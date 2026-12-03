package com.payment.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class TransactionLog {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String transactionId;
    private String userId;
    private double amount;
    private LocalEnum locale;
    private String serviceId;
    private String eservice;
    private Status status;

    public TransactionLog(){}

    public TransactionLog(String transactionId, String userId, double amount, LocalEnum locale, String serviceId, String eservice, Status status){
        this.transactionId = transactionId;
        this.userId = userId;
        this.amount = amount;
        this.locale = locale;
        this.serviceId = serviceId;
        this.eservice = eservice;
        this.status = status;
    }

    public String getTransactionId(){
        return transactionId;
    }

    public String getUserId(){
        return userId;
    }

    public double getAmount(){
        return amount;
    }

    public LocalEnum getLocale(){
        return locale;
    }

    public String getServiceId(){
        return serviceId;
    }

    public String getEService(){
        return eservice;
    }

    public Status getStatus(){
        return status;
    }

    public void setStatus(Status status){
        this.status = status;
    }

}
