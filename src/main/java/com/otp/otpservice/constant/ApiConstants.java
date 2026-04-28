package com.otp.otpservice.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** API-константы */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiConstants {
  public static final String API_AUTH = "/api/auth";
  public static final String API_ADMIN = "/api/admin";
  public static final String API_OTP = "/api/otp";

  public static final String AUTH_REGISTER = "/register";
  public static final String AUTH_LOGIN = "/login";

  public static final String ADMIN_CONFIG = "/config";
  public static final String ADMIN_USERS = "/users";

  public static final String OTP_GENERATE = "/generate";
  public static final String OTP_VALIDATE = "/validate";
}
