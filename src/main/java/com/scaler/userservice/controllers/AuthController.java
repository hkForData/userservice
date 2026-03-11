package com.scaler.userservice.controllers;

import com.scaler.userservice.dtos.SignUpRequestDto;
import com.scaler.userservice.dtos.SignUpResponseDto;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @PostMapping("/signup")
    public SignUpResponseDto signUp(SignUpRequestDto signUpRequestDto){
        return null;
    }
}
