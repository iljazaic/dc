package com.enc.danCompute.dto;

public class PaymentVerificationDTO {
    

    private final String paymentId;

    public PaymentVerificationDTO(String paymentId){
        this.paymentId = paymentId;
    }

    public String getPaymentId(){
        return paymentId;
    }

}
