package com.MigrantHealth.Backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class AbdmService {

    private final WebClient abdmWebClient;
    private final Logger log = LoggerFactory.getLogger(AbdmService.class);

    @Value("${backend.abdm.base-url}")
    private String abdmBaseUrl;

    public AbdmService(WebClient abdmWebClient) {
        this.abdmWebClient = abdmWebClient;
    }

    /**
     * Calls ABDM Generate OTP API and returns the txnId (transaction id) from ABDM response.
     * The request body differs for aadhaar vs mobile. We accept a map payload to be flexible.
     */
    public Mono<Map<String, Object>> generateOtpForAadhaar(String aadhaar) {
        var body = Map.of("aadhaar",  (Object)aadhaar);
        String uri = "/abha/api/v3/registration/aadhaar/otp";

        return doPost(uri, body);
    }

    public Mono<Map<String,Object>> generateOtpForMobile(String mobile) {
        var body = Map.of("mobile", (Object) mobile);
        String uri = "/abha/api/v3/registration/mobile/otp";
        return doPost(uri, body);
    }



    private Mono<Map<String,Object>> doPost(String uri, Map<String,Object> body) {
        String xRequestId = UUID.randomUUID().toString();
        String timestamp = OffsetDateTime.now().toString();

        log.info("Calling ABDM POST {} with x-request-id={}, timestamp={}", uri, xRequestId, timestamp);

        return abdmWebClient.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-request-id", xRequestId)
                .header("timestamp", timestamp)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .doOnNext(resp -> log.debug("ABDM response: {}", resp))
                .doOnError(err -> log.error("ABDM call failed", err));
    }
}