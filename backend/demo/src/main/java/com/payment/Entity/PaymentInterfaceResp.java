package com.payment.Entity;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class PaymentInterfaceResp {
    private Long transactionId;
    private Long status;
    private Long receiptNo;
    private String hash;
    private String key;

    public PaymentInterfaceResp(){}

    public PaymentInterfaceResp(Long transactionId, Long status, Long receiptNo, String key){
        this.transactionId = transactionId;
        this.status = status;
        this.receiptNo = receiptNo;
        this.key = key;

        String to_hash = "" + transactionId + status + receiptNo + key;
        try{
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(to_hash.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);

            byte[] hmacBytes = mac.doFinal(to_hash.getBytes(StandardCharsets.UTF_8));
            this.hash = HexFormat.of().formatHex(hmacBytes);
        }catch(NoSuchAlgorithmException | InvalidKeyException e){
            throw new IllegalArgumentException("Failed to calculate HMAC-SHA256:" + e.getMessage());
        }
    }

    public Long getTransactionId(){
        return transactionId;
    }
    public Long getStatus(){
        return status;
    }
    public Long getReceiptNo(){
        return receiptNo;
    }
}
