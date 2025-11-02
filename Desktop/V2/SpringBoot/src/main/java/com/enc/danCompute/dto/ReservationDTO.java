package com.enc.danCompute.dto;

public class ReservationDTO {
    private String host;
    private InstanceCreationForm specs;
    private int privatePort;
    private int publicPort;
    private String paymentId;


    public ReservationDTO(){}

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public InstanceCreationForm getSpecs() {
        return specs;
    }

    public void setSpecs(InstanceCreationForm specs) {
        this.specs = specs;
    }

    public int getPrivatePort() {
        return privatePort;
    }

    public void setPrivatePort(int privatePort) {
        this.privatePort = privatePort;
    }

    public int getPublicPort() {
        return publicPort;
    }

    public void setPublicPort(int publicPort) {
        this.publicPort = publicPort;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }
}
