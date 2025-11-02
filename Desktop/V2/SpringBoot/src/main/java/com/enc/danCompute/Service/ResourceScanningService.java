package com.enc.danCompute.Service;


import org.springframework.stereotype.Service;

import com.enc.danCompute.dto.InstanceCreationForm;
import com.enc.danCompute.dto.NetworkResponse;

@Service
public class ResourceScanningService {

    public String pathToMachineIPList = "/var/lib/machine-addresses.txt";

    private final Boolean canHostOnLocalhost = false;

    private final NetworkService networkService;

    private final PaymentService paymentService;

    private final LoggerService loggerService;


    public ResourceScanningService(NetworkService networkService,
                                        PaymentService paymentService,
                                        LoggerService loggerService) {
        this.networkService = networkService;
        this.paymentService = paymentService;
        this.loggerService = loggerService;
    };

    // returns the address of the best suited host machine ~ null if none can host
    public String SelectBestHostMachine(InstanceCreationForm instanceCreationForm) {

        String restURL = "http://%s:1999/v1/resources";
        java.util.concurrent.atomic.AtomicInteger bestRam = new java.util.concurrent.atomic.AtomicInteger(0);
        java.util.concurrent.atomic.AtomicReference<Double> bestStorage = new java.util.concurrent.atomic.AtomicReference<>(
                0.0);
        java.util.concurrent.atomic.AtomicReference<String> bestMachine = new java.util.concurrent.atomic.AtomicReference<>(
                null);
        double storage = paymentService.storageQuantities[instanceCreationForm.getRequestedStorage()];
        int ram = paymentService.ramQuantities[instanceCreationForm.getRequestedStorage()];
        try (java.util.stream.Stream<String> lines = java.nio.file.Files
                .lines(java.nio.file.Paths.get(pathToMachineIPList))) {

            lines.map(String::trim)
                    .filter(s -> !s.isEmpty() && !s.startsWith("#"))
                    .forEach(host -> {
                        NetworkResponse response = networkService.sendRequest(restURL.formatted(host), null);
                        // -1 if non-network error; >299 if network error
                        if (response.getStatusCode() > 0 && response.getStatusCode() <= 299) {
                            String resources = response.getContent();

                            // resources will be in following format: RAM:x|STORAGE:x
                            String splitResources[] = resources.split("\\|");
                            if (splitResources.length > 1) {
                                String[] ramParts = splitResources[0].split(":");
                                String[] storageParts = splitResources[1].split(":");
                                int machine_ram = Integer
                                        .valueOf(ramParts.length > 1 ? ramParts[1].trim() : ramParts[0].trim());
                                double machine_storage = Double.valueOf(
                                        storageParts.length > 1 ? storageParts[1].trim() : storageParts[0].trim());

                                if (machine_ram > ram
                                        && machine_storage > storage) {
                                    // can host the VM; prefer machines with larger RAM, then larger storage
                                    if (machine_ram > bestRam.get()
                                            || (machine_ram == bestRam.get() && machine_storage > bestStorage.get())) {
                                        bestRam.set(machine_ram);
                                        bestStorage.set(machine_storage);
                                        bestMachine.set(host);
                                    }
                                }
                            } else {
                                return;
                            }
                        } else {
                            loggerService.machineUnreachableLog(host);
                            System.err.println(response.getContent());
                            return;
                        }
                    });
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return null;
        }
        return bestMachine.get();
    }

    public int[] findPrivatePublicPortPair(String hostAddress) {
        int lowestPort = 1024;
        int highestPort = 65535;
        java.net.ServerSocket socket = null;
        int publicPort = -1;
        for (int port = lowestPort; port <= highestPort; port++) {
            try {
                socket = new java.net.ServerSocket(port);
                publicPort = port;
                break;
            } catch (java.io.IOException ignored) {
                // Port is in use, try next
            } finally {
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (java.io.IOException ignored) {
                    }
                }
            }
        }
        if (publicPort == -1) {
            throw new RuntimeException("No free non-root port found");
        }

        String privatePortUrl = "http://%s:1999/lowestFreePort?publicport=%s".formatted(hostAddress,
                Integer.toString(publicPort));
        NetworkResponse response = networkService.sendRequest(privatePortUrl, null);
        if (response.getStatusCode() > 0 && response.getStatusCode() <= 299) {
            return new int[] { Integer.valueOf(response.getContent()), publicPort };
        } else {
            return new int[] { -1, -1 };
        }

    }

}
