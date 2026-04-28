package com.otp.otpservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateOtpRequest {
  @NotBlank(message = "Username is required")
  private String username;

  @NotBlank(message = "OperationId is required")
  private String operationId;

  @NotBlank(message = "Channel is required")
  @Pattern(
      regexp = "email|sms|telegram|file",
      message = "Channel must be email, sms, telegram or file")
  private String channel;
}
