package com.enc.danCompute.dto;


public class InstanceCreationForm {
    private int requestedRam;
    private int requestedStorage;
    private int requestedVCPU;
    private String requestedOS;
    private String email;

    public InstanceCreationForm(int requestedRam, int requestedStorage, int requestedVCPU, String OS, String email) {
        this.requestedRam = requestedRam;
        this.requestedStorage = requestedStorage;
        this.requestedVCPU = requestedVCPU;
        this.email = email;
        this.requestedOS = OS;
    }

    public InstanceCreationForm() {
    }

    public int getRequestedRam() {
        return requestedRam;
    }

    public void setReqestedRam(int reqestedRam) {
        this.requestedRam = reqestedRam;
    }

    public int getRequestedStorage() {
        return requestedStorage;
    }

    public void setRequestedStorage(int requestedStorage) {
        this.requestedStorage = requestedStorage;
    }

    public int getRequestedVCPU() {
        return requestedVCPU;
    }

    public void setRequestedVCPU(int requestedVCPU) {
        this.requestedVCPU = requestedVCPU;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRequestedOs(){
        return requestedOS;
    }
}
