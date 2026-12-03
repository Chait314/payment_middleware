package com.payment.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.payment.Entity.PaymentExchangeResponse;
import com.payment.Service.PaymentService;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired 
    private PaymentService paymentService;

    @GetMapping("/hello")
    public ResponseEntity<String> greetTheUser(@RequestParam String name) {
        return ResponseEntity.ok("Hello " + name);
    }

    @GetMapping("/checkExisting")
    public ResponseEntity<String>checkExistingTransaction(@RequestParam String transactionId){
        boolean b = paymentService.checkExistingTransactionId(transactionId);
        if(b){
            return ResponseEntity.ok("Transaction Id:" + transactionId + " is unique");
        }
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("Transaction Id: " + transactionId + " already exists");
    }

    @GetMapping("/generatePayloadString")
    public ResponseEntity<PaymentExchangeResponse> generatePayloadString(@RequestParam String confirmationURL,@RequestParam String transactionId, @RequestParam double amount,
        @RequestParam String serviceId, @RequestParam String userID, @RequestParam String eservice, @RequestParam String appNo){
            PaymentExchangeResponse res = paymentService.sendReqBodyToMCIT(confirmationURL,transactionId,amount,serviceId,userID,eservice,appNo);
            return ResponseEntity.ok(res);
        }

    @PostMapping(
    value = "/acceptResponse",
    consumes = MediaType.TEXT_PLAIN_VALUE
    )
        public ResponseEntity<String> receivePaymentResponse(
                @RequestBody String resp) {

            System.out.println("Received response from MCIT:");
            System.out.println(resp);

            // Process the response here

            return ResponseEntity.ok("Payment response received successfully");
        }
}
