package com.otp.otpservice.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Базовые константы */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BaseConstants {
  public static final int SUCCESS_CODE_STATUS = 200;
  public static final int ONE_MINUTE_MS = 60000;
  public static final int MAX_RANDOM_BOUND = 10;
  public static final String ROLE_PREFIX = "ROLE_";
  public static final String OTP_TYPE = "OTP";
  public static final String MESSAGE = "Your OTP code: ";

  public static final int LIFETIME_MIN_SECONDS = 60;
  public static final int LIFETIME_MAX_SECONDS = 3600;
  public static final int LIFETIME_DEFAULT_SECONDS = 600;

  public static final int OTP_MIN_LENGTH = 4;
  public static final int OTP_MAX_LENGTH = 8;
  public static final int OTP_DEFAULT_LENGTH = 6;
}
