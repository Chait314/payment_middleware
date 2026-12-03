package com.payment.Service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.payment.Entity.PaymentExchangeResponse;
import com.payment.Entity.Status;
import com.payment.Entity.TransactionLog;
import com.payment.Repository.TransactionLogRepository;

import jakarta.transaction.Transactional;


@Service 
public class PaymentService {
    @Autowired
    private TransactionLogRepository transactionLogRepository;

    @Autowired 
    private RestTemplate restTemplate;

    public PaymentService(TransactionLogRepository transactionLogRepository, RestTemplate restTemplate){
        this.transactionLogRepository = transactionLogRepository;
        this.restTemplate = restTemplate;
    }

    public void saveTransactionLog(TransactionLog transactionLog){
        transactionLogRepository.save(transactionLog);
    }

    @Transactional 
    public boolean checkExistingTransactionId(String transactionId){
        return transactionLogRepository.checkExistingTransaction(transactionId) == 0;
    }

    @Transactional 
    public int updateTransactionStatus(Status status, String transactionId){
        return transactionLogRepository.UpdateExistingTransaction(status, transactionId);
    }

    @Transactional
    public String generateHash(String transactionId, double amount, String serviceId, String confirmationURL, String userID, String eservice,String appNo, String hashKey){
//         *transactionId*amount*serviceId*confirmationURL*ese
// rvice*user*appno*hashkey*

        String res_unhash = "*"+transactionId + "*" + amount +"*" + serviceId + "*" + confirmationURL +"*"+ eservice + "*" + userID +"*"+ appNo +"*"+ hashKey + "*";

        try{
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(hashKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);

            byte[] hmacBytes = mac.doFinal(res_unhash.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hmacBytes);
        }catch(NoSuchAlgorithmException | InvalidKeyException e){
            throw new IllegalArgumentException("Failed to calculate HMAC-SHA256:" + e.getMessage());
        }
    }

    @Transactional 
    public String receiveHash(String secretC){
        String url =  "http://127.0.0.1:8081/mc/getSecretHash";
        URI uri = UriComponentsBuilder.fromUriString(url)
                    .queryParam("param", secretC)
                    .build()
                    .encode()
                    .toUri();
        ResponseEntity<String>response =  restTemplate.getForEntity(uri, String.class);
        System.out.println(response.getBody());
        return response.getBody();
    }

    @Transactional
    public PaymentExchangeResponse sendReqBodyToMCIT(String confirmationURL,String transactionId, double amount, String serviceId, String userID, String eservice, String appNo){
        String hashKey = receiveHash("2098uqireojriofjqeowier948989");
        try {
            if (confirmationURL == null || !confirmationURL.matches("^www\\.[a-zA-Z0-9-]+\\.com$")) {
                throw new IllegalArgumentException("Invalid format");
            }

            if(userID != null || !userID.matches("[0-9]{11}")){
                throw new IllegalArgumentException("Invalid Qatar ID format");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Caught error: " + e.getMessage());
        }
        String hashValue = generateHash(transactionId, amount, serviceId,
            confirmationURL, userID, eservice, appNo, hashKey);
        
        String root = "https://url_of_gov/SendPaymentAction?" +
        "transactionId=" + transactionId + "&" +
        "amount=" + amount + "&" +
        "serviceId=" + serviceId + "&" +
        "confirmationURL=" + confirmationURL + "&" +
        "eservice=" + eservice + "&" + "user=" + userID + "&" +
        "appNo=" + appNo + "&" +"locale=en&" + "hash=" + hashValue;
        
        String backendURL = "http://127.0.0.1:8081/mc/generatePayloadString";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        HttpEntity<String>request = new HttpEntity<>(root, headers);

        ResponseEntity<String>response = restTemplate.postForEntity(backendURL, request, String.class);

        return new PaymentExchangeResponse(root, response.getBody());
    }
}
