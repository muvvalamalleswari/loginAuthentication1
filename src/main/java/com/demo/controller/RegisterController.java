




package com.demo.controller;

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

    @PostMapping("/register")
    public String register(@RequestBody RegisterDTO dto) {

        return registerService.register(dto);
    }
}
