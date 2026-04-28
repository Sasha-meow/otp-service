package com.otp.otpservice.service;

import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.dao.OtpCodeDao;
import com.otp.otpservice.dao.OtpConfigDao;
import com.otp.otpservice.dao.UserDao;
import com.otp.otpservice.entity.OtpCode;
import com.otp.otpservice.entity.OtpConfig;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.OtpStatus;
import com.otp.otpservice.notification.NotificationFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Сервис для работы с OTP-кодами */
@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {
  private final OtpCodeDao otpCodeDao;
  private final OtpConfigDao otpConfigDao;
  private final UserDao userDao;
  private final NotificationFactory notificationFactory;

  private final Random random = new Random();

  /** Генерирует OTP-код, сохраняет в БД и отправляет пользователю на указанный канал */
  public String generateOtpCode(String username, String operationId, String channel) {
    User user =
        userDao
            .findByUsername(username)
            .orElseThrow(
                () -> {
                  log.warn("User with username {} not found", username);
                  return new RuntimeException("User not found");
                });

    OtpConfig config = otpConfigDao.findFirstByOrderByIdDesc();
    int codeLength = config.getCodeLength();
    int lifetimeSeconds = config.getLifetimeSeconds();
    log.warn("Config {}", codeLength);

    String code = generateNumericCode(codeLength);

    OtpCode otpCode = new OtpCode();
    otpCode.setUserId(user.getId());
    otpCode.setOperationId(operationId);
    otpCode.setCode(code);
    otpCode.setStatus(OtpStatus.ACTIVE);
    otpCode.setExpiresAt(LocalDateTime.now().plusSeconds(lifetimeSeconds));

    otpCodeDao.save(otpCode);

    notificationFactory.getChannel(channel).send(user, code);

    log.info(
        "OTP code generated for user={}: channel={}, operation={}", username, channel, operationId);

    return code;
  }

  /** Проверяет введённый пользователем код */
  public boolean validateOtp(String username, String operationId, String code) {
    User user =
        userDao
            .findByUsername(username)
            .orElseThrow(
                () -> {
                  log.warn("User with username {} not found", username);
                  return new RuntimeException("User not found");
                });

    OtpCode otpCode =
        otpCodeDao
            .findByCodeAndOperationIdAndUserId(code, operationId, user.getId())
            .orElseThrow(
                () -> {
                  log.warn("Code {} for user {} not found", code, username);
                  return new RuntimeException("Code not found");
                });

    if (otpCode.getStatus() != OtpStatus.ACTIVE) {
      return false;
    }

    if (otpCode.getExpiresAt().isBefore(LocalDateTime.now())) {
      otpCode.setStatus(OtpStatus.EXPIRED);
      otpCodeDao.save(otpCode);
      return false;
    }

    otpCode.setStatus(OtpStatus.USED);
    otpCodeDao.save(otpCode);

    log.info("OTP code checked for user {}: operation={}", username, operationId);

    return true;
  }

  /** Scheduler: каждую минуту ищет просроченные коды и меняет их статус на EXPIRED */
  @Transactional
  @Scheduled(fixedDelay = BaseConstants.ONE_MINUTE_MS)
  public void checkExpiredCodes() {
    LocalDateTime now = LocalDateTime.now();

    List<OtpCode> expiredCodes = otpCodeDao.findByStatusAndExpiresAtBefore(OtpStatus.ACTIVE, now);

    if (expiredCodes.isEmpty()) {
      log.info("Expired codes not found");
      return;
    }

    expiredCodes.forEach(
        code -> {
          code.setStatus(OtpStatus.EXPIRED);
          otpCodeDao.save(code);
        });

    log.info("{} codes set EXPIRED", expiredCodes.size());
  }

  /** Генерирует рандомный код заданной длины */
  private String generateNumericCode(int length) {
    StringBuilder code = new StringBuilder();

    for (int i = 0; i < length; i++) {
      code.append(random.nextInt(BaseConstants.MAX_RANDOM_BOUND));
    }

    return code.toString();
  }
}
