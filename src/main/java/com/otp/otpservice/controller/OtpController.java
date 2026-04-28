package com.otp.otpservice.controller;

import com.otp.otpservice.constant.ApiConstants;
import com.otp.otpservice.dto.CreateOtpRequest;
import com.otp.otpservice.dto.CreateOtpResponse;
import com.otp.otpservice.dto.ValidateOtpRequest;
import com.otp.otpservice.dto.ValidateOtpResponse;
import com.otp.otpservice.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Контроллер для OTP-кодов Доступны только авторизованным юзерам */
@Slf4j
@RestController
@RequestMapping(ApiConstants.API_OTP)
@RequiredArgsConstructor
public class OtpController {
  private final OtpService otpService;

  /** Генерация OTP-кода */
  @PostMapping(ApiConstants.OTP_GENERATE)
  public ResponseEntity<CreateOtpResponse> generateOtp(
      @Valid @RequestBody CreateOtpRequest request) {
    String channel = request.getChannel();
    String username = request.getUsername();
    log.info(
        "[POST] {} - username={}, channel={}",
        ApiConstants.API_OTP + ApiConstants.OTP_GENERATE,
        username,
        channel);

    String code = otpService.generateOtpCode(username, request.getOperationId(), channel);
    log.info("[OK] OTP-code {} generated for user {} and received to {}", code, username, channel);

    return ResponseEntity.ok(new CreateOtpResponse(channel, code));
  }

  /** Валидация OTP-кода */
  @PostMapping(ApiConstants.OTP_VALIDATE)
  public ResponseEntity<ValidateOtpResponse> validateOtp(
      @Valid @RequestBody ValidateOtpRequest request) {
    String username = request.getUsername();
    String code = request.getCode();
    log.info(
        "[POST] {} - username={}, code={}",
        ApiConstants.API_OTP + ApiConstants.OTP_VALIDATE,
        username,
        code);

    boolean isValid = otpService.validateOtp(username, request.getOperationId(), code);
    log.info("[OK] OTP-code {} {}", code, isValid ? "valid" : "invalid");

    return ResponseEntity.ok(new ValidateOtpResponse(isValid));
  }
}
