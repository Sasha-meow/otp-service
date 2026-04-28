package com.otp.otpservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ValidateOtpRequest {
  @NotBlank(message = "Username is required")
  private String username;

  @NotBlank(message = "OperationId is required")
  private String operationId;

  @NotBlank(message = "Code is required")
  @Pattern(regexp = "^[0-9]+$", message = "Code must contain only digits")
  private String code;
}
