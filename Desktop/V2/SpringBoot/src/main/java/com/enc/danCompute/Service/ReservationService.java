package com.enc.danCompute.Service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.enc.danCompute.Model.Reservation;
import com.enc.danCompute.Repository.ReservationRepository;

import com.enc.danCompute.Service.LoggerService;
import com.enc.danCompute.dto.InstanceCreationForm;
import com.enc.danCompute.dto.NetworkResponse;
import com.enc.danCompute.dto.ReservationDTO;


@Service
public class ReservationService {

    private final ResourceScanningService resourceScanningService;
    private final PaymentService paymentService;
    private final NetworkService networkService;
    private final ReservationRepository reservationRepository;
    private final LoggerService loggerService;

    public ReservationService(
            ResourceScanningService resourceScanningService,
            NetworkService networkService,
            PaymentService paymentService,
            ReservationRepository reservationRepository,
            LoggerService loggerService) {
        this.resourceScanningService = resourceScanningService;
        this.networkService = networkService;
        this.paymentService = paymentService;   
        this.reservationRepository = reservationRepository;
        this.loggerService = loggerService;
    }

    public boolean requestPortReservation(int[] ports, String host) {
        int privatePort = ports[0];
        int publicPort = ports[1];

        String publicUrl = "http://localhost:1999/v1/reserve-port?port=%s".formatted(Integer.toString(publicPort));

        String privateUrl = "http://%s:1999/v1/reserve-port?port=%s".formatted(host, Integer.toString(privatePort));

        NetworkResponse publicReservationResponse = networkService.restRequest(publicUrl);
        NetworkResponse privateReservationResponse = networkService.restRequest(privateUrl);

        if (publicReservationResponse == null || privateReservationResponse == null) {
            return false;
        }

        if (publicReservationResponse.getHttpStatusCode() != null &&
                privateReservationResponse.getHttpStatusCode() != null
                &&
                publicReservationResponse.getHttpStatusCode().is2xxSuccessful()
                && privateReservationResponse.getHttpStatusCode().is2xxSuccessful()
                || publicReservationResponse.getStatusCode() <= 299
                        && privateReservationResponse.getStatusCode() <= 299) {
            return true;
        }
        return false;
    }

    private String selectHost(InstanceCreationForm form) {
        return resourceScanningService.SelectBestHostMachine(form);
    };

    private int[] findAndReservePorts(String host) throws Exception {
        int[] ports;
        try {
            ports = resourceScanningService.findPrivatePublicPortPair(host);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }

        if (ports[0] > 0 && ports[1] > 0 && ports[0] < 65535 && ports[1] < 65535) {
            if (ports[0] != ports[1]) {
                System.out.println(// warn of possible mismatches but not critical
                        "Port mismatch: private %d vs public %d on host %s".formatted(ports[0], ports[1], host));
            }
            Boolean successfullyReserved = requestPortReservation(ports, host);
            if (successfullyReserved) {
                return ports;
            } else {
                throw new Exception("Failed to reserve ports - possible race condition");
            }
        } else {
            throw new Exception("No ports found");
        }
    }

    private ReservationDTO setupReservation(String host, String paymentId, int privatePort, int publicPort,
            InstanceCreationForm form) {
        ReservationDTO reservationSetup = new ReservationDTO();
        reservationSetup.setHost(host);
        reservationSetup.setPaymentId(paymentId);
        reservationSetup.setPrivatePort(privatePort);
        reservationSetup.setPublicPort(publicPort);
        reservationSetup.setSpecs(form);
        return reservationSetup;
    }

    public ResponseEntity<?> createReservation(InstanceCreationForm form) {

        String host = selectHost(form);

        if (host != null) {
            // a machine can host;

            int portAttempt = 0;
            int maxPortAttempts = 3;

            int[] ports=null;

            while (portAttempt < maxPortAttempts && ports == null) {
                portAttempt++;
                try {
                    ports = findAndReservePorts(host);

                } catch (Exception e) {
                    loggerService.failedToReservePortsLog(host);
                }
            }
            if (ports == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed port reservation");
            }
            // genereate payment
            String paymentId;
            try {
                paymentId = paymentService.createNewPayment(form);
            } catch (Exception e) {
                loggerService.paymentCreationError();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("failure reading payment creation response");
            }

            ReservationDTO reservationSetup = setupReservation(host, paymentId, ports[0], ports[1], form);

            try {

                Reservation reservation = new Reservation(reservationSetup);
                reservation = reservationRepository.save(reservation);
                loggerService.instanceReservedLog(host, ports, form.getRequestedRam(), form.getRequestedStorage(),
                        paymentId);
                return ResponseEntity.status(HttpStatus.SEE_OTHER)
                        .header("LOCATION", "/checkout?paymentID=" + paymentId)
                        .body("successfully created reservation - waiting for payment");
            } catch (Exception e) {
                String timestamp = java.time.LocalDateTime.now().toString();

                loggerService.createLog("SAVE_ERROR", timestamp, 503, "JVM", e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to create/save instance - try again later");

            }
        } else {
            loggerService.hostNotFoundLog();
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                    .body("No machine has resources to host the entity. Service at capacity - contact Support.");
        }
    }
}
