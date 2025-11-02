package com.enc.danCompute.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.enc.danCompute.Service.PaymentService;
import com.enc.danCompute.dto.PaymentVerificationDTO;


@Controller
public class PaymentMapping {
    

    private final PaymentService paymentService;

    public PaymentMapping(PaymentService paymentService){
        this.paymentService = paymentService;
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<?> verifyPaymentPost(@RequestBody PaymentVerificationDTO payload) {
        

        String paymentId = payload.getPaymentId();


        if(paymentId==null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No paymentId provided");
        }

        return paymentService.verifyPayment(paymentId);
    }
    
}
