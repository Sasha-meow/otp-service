package com.otp.otpservice.dto;

import com.otp.otpservice.constant.BaseConstants;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OtpConfigRequest {
  @NotNull(message = "Code length is required")
  @Min(
      value = BaseConstants.OTP_MIN_LENGTH,
      message = "Code length must be at least " + BaseConstants.OTP_MIN_LENGTH)
  @Max(
      value = BaseConstants.OTP_MAX_LENGTH,
      message = "Code length must be no more than " + BaseConstants.OTP_MAX_LENGTH)
  private Integer codeLength;

  @NotNull(message = "Lifetime seconds is required")
  @Min(
      value = BaseConstants.LIFETIME_MIN_SECONDS,
      message = "Lifetime seconds must be at least " + BaseConstants.LIFETIME_MIN_SECONDS)
  @Max(
      value = BaseConstants.LIFETIME_MAX_SECONDS,
      message = "Lifetime seconds must be no more than " + BaseConstants.LIFETIME_MAX_SECONDS)
  private Integer lifetimeSeconds;
}
