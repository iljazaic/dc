package com.enc.danCompute.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.util.Optional;

import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.enc.danCompute.dto.NetworkResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class NetworkService {

    @Value("${payment.api.key}")
    private String apiKey;
    private final RestTemplate restTemplate;

    public NetworkService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // returns the response in a string
    public NetworkResponse sendRequest(String address, Optional<?> body) {
        try {
            URL url = new URL(address);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);
            connection.setRequestMethod("GET");

            int statusCode = connection.getResponseCode();

            if (statusCode > 299) {
                return new NetworkResponse("Error in request: ", statusCode);
            } else {
                String content = null;
                try (
                        BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    String inputLine;
                    StringBuilder content_builder = new StringBuilder();
                    while ((inputLine = in.readLine()) != null) {
                        content_builder.append(inputLine);
                    }
                    content = content_builder.toString();
                    return new NetworkResponse(content, statusCode);
                } catch (Exception e) {
                    System.err.println("Error reading HTTP answer from %s".formatted(address));

                    return new NetworkResponse("Error reading HTTP answer", statusCode);

                } finally {
                    connection.disconnect();
                }
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
            return new NetworkResponse("malformed url", -1);
        } catch (ProtocolException e) {
            e.printStackTrace();
            return new NetworkResponse("protocol malfunctioned", -1);
        } catch (IOException e) {
            e.printStackTrace();
            return new NetworkResponse("no connection could be established", -1);

        }

    }

    public NetworkResponse sendPostRequest(String url, String payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", apiKey);
            HttpEntity<String> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class);
            return new NetworkResponse(response.getBody(), response.getStatusCode());
        } catch (Exception e) {
            return new NetworkResponse(e.getMessage(), -1);
        }
    }

    // send rest request
    public NetworkResponse restRequest(String url) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", apiKey);

            // String url = "https://test.api.dibspayment.eu/v1/payments/" + paymentId;
            HttpEntity<Void> httpEntity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, httpEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(response.getBody());

                NetworkResponse toReturn = new NetworkResponse(response.getStatusCode());
                toReturn.setJson(jsonNode);
                return toReturn;
            }
            return new NetworkResponse(response.getStatusCode());
        } catch (HttpClientErrorException e) {
            System.out.println("Error in parsing, issues detected, idk");
        } catch (JsonMappingException e) {
            e.printStackTrace();
            return new NetworkResponse(HttpStatusCode.valueOf(503));
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return new NetworkResponse(HttpStatusCode.valueOf(503));

        }
        return new NetworkResponse(HttpStatusCode.valueOf(503));
    }
}
