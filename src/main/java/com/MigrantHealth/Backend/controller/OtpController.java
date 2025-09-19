package com.MigrantHealth.Backend.controller;

import com.MigrantHealth.Backend.dto.OtpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/abha-otp")
public class OtpController {

    // In-memory storage for txnId -> OTP mapping
    private static final Map<String, String> otpStore = new HashMap<>();

    // POST /abha-otp/generate
    @PostMapping("/generate")
    public ResponseEntity<?> generateOtp(@RequestBody OtpRequest request) {
        boolean hasMobile = request.getMobile() != null && !request.getMobile().isBlank();
        boolean hasAadhaar = request.getAadhaar() != null && !request.getAadhaar().isBlank();

        if (!hasMobile && !hasAadhaar) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Either 'mobile' or 'aadhaar' is required in request body");
            return ResponseEntity.badRequest().body(err);
        }

        // Simulate delay like real SMS sending
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        String txnId = UUID.randomUUID().toString();
        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        // Save OTP in store
        otpStore.put(txnId, otp);

        Map<String, Object> resp = new HashMap<>();
        resp.put("txnId", txnId);
        resp.put("message", "OTP sent to " + (hasMobile ? request.getMobile() : request.getAadhaar()));
        resp.put("demoOtp", otp); // ⚠️ Demo only: expose OTP so UI/Postman can pre-fill

        return ResponseEntity.ok(resp);
    }

    // POST /abha-otp/verify
    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        String txnId = body.get("txnId");
        String otp = body.get("otp");

        if (txnId == null || txnId.isBlank() || otp == null || otp.isBlank()) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Both 'txnId' and 'otp' are required");
            return ResponseEntity.badRequest().body(err);
        }

        String storedOtp = otpStore.get(txnId);
        if (storedOtp != null && storedOtp.equals(otp)) {
            otpStore.remove(txnId); // one-time use
            Map<String, Object> success = new HashMap<>();
            success.put("status", "success");
            success.put("message", "OTP verified, worker linked");
            success.put("abhaId", "demo-abha-001");
            return ResponseEntity.ok(success);
        } else {
            Map<String, Object> fail = new HashMap<>();
            fail.put("status", "failed");
            fail.put("message", "Invalid OTP or txnId");
            return ResponseEntity.status(401).body(fail);
        }
    }
}
