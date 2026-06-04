package org.example.controller;

import org.example.dto.CallRateCalculateRequest;
import org.example.dto.CallRateCalculateResponse;
import org.example.service.CallRateCalculateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequestMapping("/call-rates")
public class CallRateController {
    private final CallRateCalculateService callRateCalculateService;

    @Autowired
    public CallRateController(CallRateCalculateService callRateCalculateService) {
        this.callRateCalculateService = callRateCalculateService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<?> calculate(@RequestBody CallRateCalculateRequest request) {
        try {
            CallRateCalculateResponse response = callRateCalculateService.calculate(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("message", e.getMessage()));
        }
    }
}
