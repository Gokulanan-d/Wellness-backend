package com.MigrantHealth.Backend.controller;

import com.MigrantHealth.Backend.service.AbdmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/workers")
public class AbdmController {

    private final AbdmService abdmService;
    private final Logger log = LoggerFactory.getLogger(AbdmController.class);

    public AbdmController(AbdmService abdmService) {
        this.abdmService = abdmService;
    }

    @PostMapping("/abha-otp/generate")
    public ResponseEntity<?> generateOtp(@RequestBody Map<String, String> payload) {
        // payload can be { "aadhaar": "xxxx" } OR { "mobile": "9876543210" }
        if (payload.containsKey("aadhaar")) {
            Mono<Map<String,Object>> mono = abdmService.generateOtpForAadhaar(payload.get("aadhaar"));
            Map<String,Object> resp = mono.block(); // blocking for simple sync API
            return ResponseEntity.ok(resp);
        } else if (payload.containsKey("mobile")) {
            Mono<Map<String,Object>> mono = abdmService.generateOtpForMobile(payload.get("mobile"));
            Map<String,Object> resp = mono.block();
            return ResponseEntity.ok(resp);
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Provide either 'aadhaar' or 'mobile' in request body"));
        }
    }
}