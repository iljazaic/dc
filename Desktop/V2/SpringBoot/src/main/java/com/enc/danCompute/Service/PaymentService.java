package com.enc.danCompute.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.enc.danCompute.Service.LoggerService;
import com.enc.danCompute.dto.InstanceCreationForm;
import com.enc.danCompute.dto.NetworkResponse;

@Service
public class PaymentService {
  public final int ramPrices[] = {
      1400, 1900, 2500, 2900, 3500, 3900
  };
  public final int storagePrices[] = {
      1300, 1500, 1900, 2500, 2900, 3500
  };

  public final int ramQuantities[] = {
      200, 250, 350, 400, 450, 500
  };
  public final double storageQuantities[] = {
      0.5, 1, 5, 10, 25, 50
  };

  @Value("${payment.api.key}")
  private String apiKey;

  private final NetworkService networkService;


  private final RestTemplate restTemplate;
  private final String jsonTemplate = """
          {
        "order": {
          "items": [
            {
              "reference": "RA01",
              "name": "RAM",
              "quantity": %s,
              "unit": "mb",
              "unitPrice": %s,
              "grossTotalAmount": %s,
              "netTotalAmount": %s
            },
            {
              "reference": "ST01",
              "name":"STORAGE",
              "quantity": %s,
              "unit": "gb",
              "unitPrice":%s,
              "grossTotalAmount":%s,
              "netTotalAmount":%s
            }
          ],
          "amount": %s,
          "currency": "%s"
        },
        "checkout": {
          "url": "http://localhost:8080/checkout",
          "termsUrl": "http://localhost:8080/terms",
          "charge": true,
          "consumerType": {
            "supportedTypes": [
              "B2C"
            ],
            "default": "B2C"
          },
          "merchantHandlesConsumerData": true,
          "consumer": {
            "email":"%s"
          }
        }
      }""";
  private final String currency = "DKK";

  public PaymentService(RestTemplate restTemplate,
      NetworkService networkService) {
    this.restTemplate = restTemplate;
    this.networkService = networkService;
  }

  public ResponseEntity<?> verifyPayment(String paymentId) {
    if (paymentId == null || paymentId.isEmpty()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No paymentId provided");
    }

    NetworkResponse response = networkService
        .restRequest("https://test.api.dibspayment.eu/v1/payments/" + paymentId);
    if (((Integer) response.getStatusCode() != null && response.getStatusCode() > 0
        && response.getStatusCode() < 299)
        || (response.getHttpStatusCode() != null && response.getHttpStatusCode().is2xxSuccessful())) {
      JsonNode charged = response.getJson().findValue("charged");
      JsonNode reserved = response.getJson().findValue("reservedd");

      Boolean verified =  (charged != null && charged.asDouble(0) > 0) || (reserved != null && reserved.asDouble(0) > 0);

      if(verified){
        return ResponseEntity.ok().body("Payment successfully verified - beginning deployment");
      }else{
        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body("Payment could not be verified - contact support");
      }
    } else {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("paymentId most likely invalid or possible payment provider issue");
    }
  }

  private String createPaymentJson(InstanceCreationForm form) {
    String email = form.getEmail() != null ? form.getEmail() : "not@provid.ed";

    String toReturn = jsonTemplate.formatted(
        Integer.valueOf(ramQuantities[form.getRequestedRam()]),
        Integer.valueOf(ramPrices[form.getRequestedRam()] / ramQuantities[form.getRequestedRam()]),
        Integer.valueOf(ramPrices[form.getRequestedRam()]),
        Integer.valueOf(ramPrices[form.getRequestedRam()]),
        Double.valueOf(storageQuantities[form.getRequestedStorage()]),
        Integer.valueOf((int) Math
            .floor(storagePrices[form.getRequestedStorage()] / storageQuantities[form.getRequestedStorage()])),
        Integer.valueOf(storagePrices[form.getRequestedStorage()]),
        Integer.valueOf(storagePrices[form.getRequestedStorage()]),
        Integer.valueOf(storagePrices[form.getRequestedStorage()] + ramPrices[form.getRequestedRam()]),
        currency,
        email);

    return toReturn;
  }

  public String createNewPayment(InstanceCreationForm form) throws Exception {//retruns paymentId to embed into url
    String jsonPayload = createPaymentJson(form);
    NetworkResponse response = networkService.sendPostRequest("https://test.api.dibspayment.eu/v1/payments",
        jsonPayload);
    if (!response.getHttpStatusCode().is2xxSuccessful()) {
      throw new Exception("payment creation failed - %s".formatted(response.getHttpStatusCode().toString()));
    }
    ObjectMapper objectMapper = new ObjectMapper();
    String paymentId = null;
    try {
      JsonNode jsonNode = objectMapper.readTree(response.getContent());
      paymentId = jsonNode.get("paymentId").asText();
      return paymentId;

    } catch (Exception e) {
      throw new Exception(e.getMessage());
    }

  }

}
