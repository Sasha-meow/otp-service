package com.otp.otpservice.service;

import com.otp.otpservice.dao.OtpCodeDao;
import com.otp.otpservice.dao.OtpConfigDao;
import com.otp.otpservice.dao.UserDao;
import com.otp.otpservice.dto.OtpConfigRequest;
import com.otp.otpservice.entity.OtpConfig;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.Role;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Сервис для работы с административным функционалом: конфигурация и юзеры */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {
  private final UserDao userDao;
  private final OtpConfigDao otpConfigDao;
  private final OtpCodeDao otpCodeDao;

  /** При старте приложения создаёт дефолтную конфигурацию OTP, если её нет */
  @PostConstruct
  public void initOtpConfig() {
    if (otpConfigDao.count() == 0) {
      OtpConfig defaultConfig = new OtpConfig();
      otpConfigDao.save(defaultConfig);
      log.info(
          "Default OTP config created: codeLength={}, lifetimeSeconds={}",
          defaultConfig.getCodeLength(),
          defaultConfig.getLifetimeSeconds());
    }
  }

  /** Возвращает текущую конфигурацию OTP */
  public OtpConfig getConfig() {
    return otpConfigDao.findFirstByOrderByIdDesc();
  }

  /** Обновляет конфигурацию OTP */
  public OtpConfig updateConfig(OtpConfigRequest otpConfig) {
    OtpConfig config = otpConfigDao.findFirstByOrderByIdDesc();
    config.setCodeLength(otpConfig.getCodeLength());
    config.setLifetimeSeconds(otpConfig.getLifetimeSeconds());

    return otpConfigDao.save(config);
  }

  /** Возвращает список всех пользователей с ролью USER */
  public List<User> getAllUsers() {
    return userDao.findAllByRole(Role.USER);
  }

  /** Удаляет пользователя по id */
  @Transactional
  public void deleteUser(Long userId) {
    User user =
        userDao
            .findById(userId)
            .orElseThrow(
                () -> {
                  log.warn("User with id={} not found", userId);
                  return new RuntimeException("User not found");
                });

    if (user.getRole().equals(Role.ADMIN)) {
      log.warn("User={} is an ADMIN. Can`t delete admin", userId);
      throw new RuntimeException("Can`t delete admin");
    }

    userDao.deleteById(userId);
    otpCodeDao.deleteByUserId(userId);
  }
}
