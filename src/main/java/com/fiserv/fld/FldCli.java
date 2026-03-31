package com.fiserv.fld;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FldCli {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printUsage();
            return;
        }

        FldConfig config = FldConfig.fromEnvironment();
        MastercardFldClient client = new MastercardFldClient(config);

        String operation = args[0];
        ApiResponse response;

        switch (operation) {
            case "submit-mastercard" -> response = client.submitMastercardFraud(resolvePayload(args, 1, sampleSubmitMastercard()));
            case "update-mastercard" -> response = client.updateMastercardFraud(resolvePayload(args, 1, sampleUpdateMastercard()));
            case "submit-issuer" -> response = client.submitIssuerFraud(resolvePayload(args, 1, sampleSubmitIssuer()));
            case "update-issuer" -> response = client.updateIssuerFraud(resolvePayload(args, 1, sampleUpdateIssuer()));
            case "fraud-state" -> response = client.changeFraudState(resolvePayload(args, 1, sampleFraudState()));
            case "status" -> {
                String ica = args.length > 1 ? args[1] : "1076";
                String refId = args.length > 2 ? args[2] : "225277f5-3c67-41a2-8aeb-106a9a98537f";
                String acn = args.length > 3 ? args[3] : null;
                response = client.getFraudStatus(ica, refId, acn);
            }
            default -> {
                System.err.println("Operacion no soportada: " + operation);
                printUsage();
                return;
            }
        }

        System.out.println("HTTP " + response.statusCode());
        System.out.println("Content-Type: " + response.contentType());
        System.out.println(response.body());
    }

    private static String resolvePayload(String[] args, int index, String fallbackJson) throws IOException {
        if (args.length <= index) {
            return fallbackJson;
        }
        Path payloadFile = Path.of(args[index]);
        return Files.readString(payloadFile, StandardCharsets.UTF_8);
    }

    private static String sampleSubmitMastercard() throws Exception {
        Map<String, Object> payload = basePayload();
        payload.put("providerId", "10");
        payload.put("transactionIdentifiers", new Object[]{
                Map.of("cfcKey", "ARN", "cfcValue", "0712141161891099999900")
        });
        payload.put("cardNumber", "5505135664572870008");
        payload.put("transactionAmount", "1000");
        payload.put("transactionDate", "20260115");
        payload.put("fraudTypeCode", "01");
        payload.put("accountDeviceType", "1");
        payload.put("cardInPossession", "Y");
        return MAPPER.writeValueAsString(payload);
    }

    private static String sampleUpdateMastercard() throws Exception {
        Map<String, Object> payload = basePayload();
        payload.put("providerId", "10");
        payload.put("auditControlNumber", "123111111000025");
        payload.put("fraudTypeCode", "01");
        payload.put("accountDeviceType", "1");
        payload.put("cardInPossession", "Y");
        return MAPPER.writeValueAsString(payload);
    }

    private static String sampleSubmitIssuer() throws Exception {
        Map<String, Object> payload = new HashMap<>(basePayload());
        payload.put("transactionIdentifiers", new Object[]{
                Map.of("cfcKey", "ARN", "cfcValue", "01111114320000000032087")
        });
        payload.put("acquirerId", "2742");
        payload.put("cardNumber", "5587450000000008074");
        payload.put("fraudTypeCode", "01");
        payload.put("fraudSubTypeCode", "U");
        payload.put("cardProductCode", "CIR");
        payload.put("transactionDate", "20260115");
        payload.put("settlementDate", "20260116");
        payload.put("transactionAmount", "56823");
        payload.put("transactionCurrencyCode", "840");
        payload.put("billingAmount", "56823");
        payload.put("billingCurrencyCode", "840");
        payload.put("merchantId", "6698696");
        payload.put("merchantName", "BANKNEWPORT");
        payload.put("merchantCity", "Phoenix");
        payload.put("merchantStateProvinceCode", "AZ");
        payload.put("merchantCountryCode", "USA");
        payload.put("merchantPostalCode", "85001");
        payload.put("merchantCategoryCode", "6011");
        payload.put("terminalAttendanceIndicator", "0");
        payload.put("terminalId", "5055D305");
        payload.put("terminalOperatingEnvironment", "1");
        payload.put("cardholderPresenceIndicator", "0");
        payload.put("cardPresenceIndicator", "1");
        payload.put("cardInPossession", "Y");
        payload.put("catLevelIndicator", "2");
        payload.put("terminalCapabilityIndicator", "0");
        payload.put("posEntryMode", "00");
        payload.put("cvcInvalidIndicator", "M");
        payload.put("avsResponseCode", "U");
        payload.put("authResponseCode", "00");
        payload.put("accountDeviceType", "A");
        return MAPPER.writeValueAsString(payload);
    }
@SuppressWarnings("unchecked")
    private static String sampleUpdateIssuer() throws Exception {
    Map<String, Object> payload = null;
    try {
        payload = MAPPER.readValue(sampleSubmitIssuer(), Map.class);
    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
        throw new RuntimeException(e);
    } catch (JsonMappingException e) {
        throw new RuntimeException(e);
    }
    payload.put("auditControlNumber", "123111111000025");
        return MAPPER.writeValueAsString(payload);
    }

    private static String sampleFraudState() throws Exception {
        Map<String, Object> payload = basePayload();
        payload.put("providerId", "10");
        payload.put("auditControlNumber", "123111111000025");
        payload.put("operationType", "FDE");
        return MAPPER.writeValueAsString(payload);
    }

    private static Map<String, Object> basePayload() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("refId", UUID.randomUUID().toString());
        payload.put("timestamp", "2026-03-17T10:00:00-06:00");
        payload.put("icaNumber", "1076");
        return payload;
    }

    private static void printUsage() {
        System.out.println("Uso: mvn exec:java -Dexec.args=\"<operacion> [args...]\"");
        System.out.println("Operaciones:");
        System.out.println("  submit-mastercard [ruta-json]");
        System.out.println("  update-mastercard [ruta-json]");
        System.out.println("  submit-issuer [ruta-json]");
        System.out.println("  update-issuer [ruta-json]");
        System.out.println("  fraud-state [ruta-json]");
        System.out.println("  status [ica] [ref_id] [acn]");
    }
}

