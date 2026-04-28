package com.otp.otpservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateOtpResponse {
  private String channel;
  private String code;
}
