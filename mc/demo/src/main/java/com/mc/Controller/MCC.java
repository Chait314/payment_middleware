package com.mc.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mc.Service.MCS;
import com.mc.entity.Response;
import com.mc.entity.TransInfo;


@RestController 
@RequestMapping("/mc")
public class MCC {

    @Autowired 
    private MCS mcservice;

    @GetMapping("/getSecretHash")
    public ResponseEntity<String> getMethodName(@RequestParam String param) {
        return ResponseEntity.ok("ExampleHash" + param + "ExampleHash");
    }

    @PostMapping(
        value = "/generatePayloadString",
        consumes = MediaType.TEXT_PLAIN_VALUE
    )
    public ResponseEntity<String> getReceiveRequestandResponse(@RequestBody String root){
        try{
            System.out.println(root);
            TransInfo trans = mcservice.extractComponentsOfRequest(root);
            String confirmationURL = trans.getConfirmationURL();
            String transactionId = trans.getTransactionId();

            int status = 0;
            String receiptNo = "23091233123";
            String hash = mcservice.generateHash(transactionId, status, receiptNo);

            Response response = new Response(confirmationURL, transactionId, status, receiptNo, hash);

            // generate response string
            String resp = confirmationURL + "?" + "transactionId=" + transactionId + "&" 
                    + "status=" + status + "&" + "receiptNo=" + receiptNo + "&"
                    + "hash=" + hash;

            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.TEXT_PLAIN);
            HttpEntity<String>request = new HttpEntity<>(resp, httpHeaders);
            mcservice.takeResponse(request);
            return ResponseEntity.ok(resp);

        }catch(NullPointerException e){
            throw new NullPointerException("Failed to get request: " + e.getMessage());
        }
    }
}
