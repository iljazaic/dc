package com.enc.danCompute.Model;

import com.enc.danCompute.dto.InstanceCreationForm;
import com.enc.danCompute.dto.ReservationDTO;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Reservation {
    private final int reqRamNumber;
    private final int reqStorageNumber;
    private final String reqOsString;
    private final int reqCPUNumber;
    private String paymentId;
    private Boolean isCompleted;
    private String host;
    private int publicPort;
    private int privatePort;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    
    public Reservation(
            ReservationDTO reservation) {
        InstanceCreationForm requirements = reservation.getSpecs();
        this.reqRamNumber = requirements.getRequestedRam();
        this.reqStorageNumber = requirements.getRequestedStorage();
        this.reqOsString = requirements.getRequestedOs();
        this.reqCPUNumber = requirements.getRequestedVCPU();
        this.host = reservation.getHost();
        this.publicPort = reservation.getPublicPort();
        this.privatePort = reservation.getPrivatePort();
        this.paymentId = reservation.getPaymentId();
        this.isCompleted = false;
    }

    public int getReqRamNumber() {
        return reqRamNumber;
    }

    public int getReqStorageNumber() {
        return reqStorageNumber;
    }

    public String getReqOsString() {
        return reqOsString;
    }

    public int getReqCPUNumber() {
        return reqCPUNumber;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public Boolean getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPublicPort() {
        return publicPort;
    }

    public void setPublicPort(int publicPort) {
        this.publicPort = publicPort;
    }

    public int getPrivatePort() {
        return privatePort;
    }

    public void setPrivatePort(int privatePort) {
        this.privatePort = privatePort;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

}
