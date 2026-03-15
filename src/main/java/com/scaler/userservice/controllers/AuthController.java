package com.scaler.userservice.controllers;

import com.scaler.userservice.dtos.LogInResponseDto;
import com.scaler.userservice.dtos.RequestStatus;
import com.scaler.userservice.dtos.SignUpRequestDto;
import com.scaler.userservice.dtos.SignUpResponseDto;
import com.scaler.userservice.exceptions.WrongPasswordException;
import com.scaler.userservice.services.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private AuthService authService;
     public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/signup")
    public ResponseEntity<SignUpResponseDto> signUp( @RequestBody SignUpRequestDto signUpRequestDto){
         SignUpResponseDto response = new SignUpResponseDto();
         try{
             if(authService.signUp(signUpRequestDto.getEmail(), signUpRequestDto.getPassword())){
                 response.setRequestStatus(RequestStatus.SUCCESS);
                 response.setMessage("User created successfully");
             }
             else{
                 response.setRequestStatus(RequestStatus.FAILURE);
                 response.setMessage("User already exists");
             }
             return new ResponseEntity<>(response, HttpStatus.OK);
         }
         catch (Exception e){
             response.setRequestStatus(RequestStatus.FAILURE);
             response.setMessage(e.getMessage());
             return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
         }


    }
    @PostMapping("/login")
    public ResponseEntity<LogInResponseDto> login(@RequestBody SignUpRequestDto signUpRequestDto){
        try {
                String token = authService.login(signUpRequestDto.getEmail(), signUpRequestDto.getPassword());
                LogInResponseDto logInDto = new LogInResponseDto();
                logInDto.setRequestStatus(RequestStatus.SUCCESS);
                logInDto.setMessage("Login successful");
                MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
                headers.add("Authorization", "Bearer " + token);

                ResponseEntity<LogInResponseDto> response = new ResponseEntity<>(logInDto, headers, HttpStatus.OK);
                return response;
                //return ResponseEntity.ok().headers((HttpHeaders) headers).body(logInDto);
        }
        catch(WrongPasswordException e){
            LogInResponseDto logInDto = new LogInResponseDto();
            logInDto.setRequestStatus(RequestStatus.FAILURE);
            logInDto.setMessage(e.getMessage());
            return new ResponseEntity<>(logInDto, HttpStatus.BAD_REQUEST);
        }
        catch (Exception e){
            LogInResponseDto logInDto = new LogInResponseDto();
            logInDto.setRequestStatus(RequestStatus.FAILURE);
            logInDto.setMessage(e.getMessage());
            return new ResponseEntity<>(logInDto, HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/validate")
    public boolean validate(@RequestParam("token") String token){
        authService.validateToken(token);
        return true;
    }
}
