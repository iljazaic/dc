package com.enc.danCompute.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.springframework.stereotype.Service;

@Service
public class LoggerService {

    public LoggerService() {
    }

    private String logForm = """
            {
                "headers": {
                    "type": "%s",
                    "timestamp": "%s",
                    "status": %s
                },
                "content": {
                    "source": "%s",
                    "body": "%s"
                }
            }
            """;

    public void hostNotFoundLog() {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("HOST_NOT_FOUND", timestamp, Integer.toString(404), "service",
                "No host could be found");

        try {
            File logDir = new File("/var/lib/logs/dancompute");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            String safeTimestamp = timestamp.replaceAll("[^a-zA-Z0-9-_]", "_");
            String filename = "log_" + safeTimestamp + ".json";
            File logFile = new File(logDir, filename);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile))) {
                writer.write(log);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void invalidPortsLog(String host) {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("INVALID_PORT", timestamp, Integer.toString(400), host,
                "One or more invalid ports assigned");

        try {
            File logDir = new File("/var/lib/logs/dancompute");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            String safeTimestamp = timestamp.replaceAll("[^a-zA-Z0-9-_]", "_");
            String filename = "log_" + safeTimestamp + ".json";
            File logFile = new File(logDir, filename);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile))) {
                writer.write(log);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void paymentCreationError() {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("PAYMENT_CREATION_ERROR", timestamp, Integer.toString(500), "service",
                "Error occurred during payment creation");

        try {
            File logDir = new File("/var/lib/logs/dancompute");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            String safeTimestamp = timestamp.replaceAll("[^a-zA-Z0-9-_]", "_");
            String filename = "log_" + safeTimestamp + ".json";
            File logFile = new File(logDir, filename);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile))) {
                writer.write(log);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void instanceCreatedLog(String host, int[] ports, int ram, double storage) {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("INSTANCE_CREATED", timestamp, Integer.toString(201), host,
                String.format("Instance created with RAM: %d, Storage: %.2f, Ports: %s", ram, storage,
                        java.util.Arrays.toString(ports)));

        createLog("INSTANCE_CREATED", timestamp, 201, host, log);
    }

    public void instanceReservedLog(String host, int[] ports, int ram, double storage, String paymentId) {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("INSTANCE_RESERVED", timestamp, Integer.toString(201), host,
                String.format("Instance reserved with RAM: %d, Storage: %.2f, Ports: %s, Payment ID: %s", ram, storage,
                        java.util.Arrays.toString(ports), paymentId));

        createLog("INSTANCE_RESERVED", timestamp, 201, host, log);
    }

    public void paymentConfirmedLog(String paymentId) {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("PAYMENT_CONFIRMED", timestamp, Integer.toString(200), "service",
                String.format("Payment confirmed with ID: %s", paymentId));

        createLog("PAYMENT_CONFIRMED", timestamp, 200, "service", log);
    }

    public void machineUnreachableLog(String machineIp) {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("MACHINE_UNREACHABLE", timestamp, Integer.toString(503), machineIp,
                "Machine is not responding to connection attempts");

        createLog("MACHINE_UNREACHABLE", timestamp, 503, machineIp, log);
    }

    public void failedToReservePortsLog(String machineIp) {
        String timestamp = java.time.LocalDateTime.now().toString();
        String log = logForm.formatted("FAILED_TO_RESERVE_PORTS", timestamp, Integer.toString(500), machineIp,
                "Failed to reserve ports on the machine");

        createLog("FAILED_TO_RESERVE_PORTS", timestamp, 500, machineIp, log);
    }

    public void createLog(String type, String timestamp, int status, String source, String content) {
        String log = logForm.formatted(type, timestamp, Integer.toString(status), source, content);

        try {
            File logDir = new File("/var/lib/logs/dancompute");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            String safeTimestamp = timestamp.replaceAll("[^a-zA-Z0-9-_]", "_");
            String filename = "log_" + safeTimestamp + ".json";
            File logFile = new File(logDir, filename);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile))) {
                writer.write(log);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
