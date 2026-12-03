package com.mc.Service;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.mc.entity.TransInfo;

import jakarta.transaction.Transactional;

@Service 
public class MCS {
    @Autowired 
    private RestTemplate restTemplate;

    public MCS(RestTemplate restTemplate){
        this.restTemplate = restTemplate;
    }

    // "transactionId=" + transactionId + "&" + 
    //     "amount=" + amount + "&" +
    //     "serviceId=" + serviceId + "&" + 
    //     "confirmationURL=" + confirmationURL + "&" + 
    //     "eservice=" + eservice + "&" + "user=" + userID + "&" +
    //     "appNo=" + appNo + "&" +"locale=en&" + "hash=" + hashValue;
    @Transactional 
    public TransInfo extractComponentsOfRequest(String str){
        String confirmationURL = extractBetween(str, "confirmationURL=");
        String transactionId = extractBetween(str, "transactionId=");
        String amt = extractBetween(str, "amount=");
        String eservice = extractBetween(str, "eservice=");
        String user = extractBetween(str, "user=");
        String appNo = extractBetween(str, "appNo=");
        String locale = extractBetween(str, "locale=");
        String hash = extractBetween(str, "hash=");

        double amount = Double.parseDouble(amt);

        TransInfo transInfo = new TransInfo(confirmationURL, transactionId, amount, eservice, user, locale, eservice, appNo, hash);
        System.out.println(confirmationURL + "\n" + transactionId + "\n" + amt + "\n" + eservice + "\n" +
            user + "\n" + appNo + "\n" + locale + "\n" + hash
        );
        return transInfo;
    }

    public String extractBetween(String str, String a){
        int indA = str.indexOf(a);
        int indB = indA + a.length();

        String res = "";
        int i = indB;
        while(i < str.length() && str.charAt(i) != '&'){
            res = res + str.charAt(i);
            i++;
        }
        return res;
    }
    @Transactional 
    public String generateHash(String transactionId, int status, String receiptNo){
        String hashKey = "0293urjfewo2384";
        String og = "*" + transactionId + "*" + status + "*" + receiptNo + "*" + hashKey + "*";
        
        // try{
        //     Mac mac = Mac.getInstance("HmacSHA256");
        //     SecretKeySpec secretKeySpec = new SecretKeySpec(hashKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        //     mac.init(secretKeySpec);

        //     byte[] hmacBytes = mac.doFinal(res_unhash.getBytes(StandardCharsets.UTF_8));
        //     return HexFormat.of().formatHex(hmacBytes);
        // }catch(NoSuchAlgorithmException | InvalidKeyException e){
        //     throw new IllegalArgumentException("Failed to calculate HMAC-SHA256:" + e.getMessage());
        // }

        try{
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(hashKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);

            byte[] hmacBytes = mac.doFinal(og.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hmacBytes);
        }catch(NoSuchAlgorithmException | InvalidKeyException e){
            throw new IllegalArgumentException("Failed to calculate HMAC-sha256:" + e.getMessage());
        }
    }

    public void takeResponse(HttpEntity<String>request){
        ResponseEntity<String>paymentResponse = restTemplate.postForEntity(
            "http://127.0.0.1:8080/payment/acceptResponse",
            request,
            String.class
        );
        System.out.println("Payment application response: "
                + paymentResponse.getBody());
    }
}
