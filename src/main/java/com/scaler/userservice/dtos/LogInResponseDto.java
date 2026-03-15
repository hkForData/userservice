package com.scaler.userservice.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogInResponseDto {
    private RequestStatus requestStatus;
    private String message;
}
