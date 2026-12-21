
package com.demo.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.demo.dto.RegisterDTO;
import com.demo.service.RegisterService;

@RestController
@RequestMapping("/api")
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    // Send OTP
    @PostMapping("/register/send-otp")
    public String sendOtp(@RequestBody RegisterDTO dto) {
        return registerService.sendOtp(dto);
    }

    // Verify OTP and register
    @PostMapping("/register/verify-otp")
    public String verifyOtp(@RequestBody Map<String, String> request) {

        String email = request.get("email");
        String otp = request.get("otp");

        return registerService.verifyOtp(email, otp);
    }
}

