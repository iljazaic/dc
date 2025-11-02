package com.enc.danCompute.dto;

import org.springframework.http.HttpStatusCode;

import com.fasterxml.jackson.databind.JsonNode;

public class NetworkResponse {
    private String content;
    private int statusCode;
    private JsonNode json;
    private HttpStatusCode httpStatusCode;


    public NetworkResponse(String content, HttpStatusCode code){
        this.httpStatusCode = code;
        this.content = content;
    }

    public NetworkResponse(String content, int statusCode) {
        this.content = content;
        this.statusCode = statusCode;
    }

    public NetworkResponse(int statusCode) {
        this.statusCode = statusCode;
    }

    public NetworkResponse(HttpStatusCode statusCode) {
        this.httpStatusCode = statusCode;
    }

    public void setJson(JsonNode json) {
        this.json = json;
    }

    public JsonNode getJson() {
        return this.json;
    }

    public String getContent() {
        return content;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public HttpStatusCode getHttpStatusCode() {
        return httpStatusCode;
    }

}
