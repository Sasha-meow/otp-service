package com.otp.otpservice.controller;

import com.otp.otpservice.constant.ApiConstants;
import com.otp.otpservice.dto.OtpConfigRequest;
import com.otp.otpservice.entity.OtpConfig;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Контроллер для администратора. Все эндпоинты доступны только роли ADMIN */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.API_ADMIN)
public class AdminController {
  private final AdminService adminService;

  /** Получение текущей конфигурации OTP */
  @GetMapping(ApiConstants.ADMIN_CONFIG)
  public ResponseEntity<OtpConfig> getConfig() {
    log.info(
        "[GET] {} - fetching configuration", ApiConstants.API_ADMIN + ApiConstants.ADMIN_CONFIG);

    OtpConfig config = adminService.getConfig();
    log.info(
        "[OK] Configuration fetched: codeLength={}, lifetimeSeconds={}",
        config.getCodeLength(),
        config.getLifetimeSeconds());

    return ResponseEntity.ok(config);
  }

  /** Обновление текущей конфигурации OTP */
  @PutMapping(ApiConstants.ADMIN_CONFIG)
  public ResponseEntity<OtpConfig> updateConfig(@Valid @RequestBody OtpConfigRequest config) {
    log.info(
        "[PUT] {} - codeLength={}, lifetimeSeconds={}",
        ApiConstants.API_ADMIN + ApiConstants.ADMIN_CONFIG,
        config.getCodeLength(),
        config.getLifetimeSeconds());

    OtpConfig updatedConfig = adminService.updateConfig(config);
    log.info(
        "[OK] Configuration updated: codeLength={}, lifetimeSeconds={}",
        updatedConfig.getCodeLength(),
        updatedConfig.getLifetimeSeconds());

    return ResponseEntity.ok(updatedConfig);
  }

  /** Получение списка юзеров, не являющихся админами */
  @GetMapping(ApiConstants.ADMIN_USERS)
  public ResponseEntity<List<User>> getUsers() {
    log.info(
        "[GET] {} - fetching all non-admin users",
        ApiConstants.API_ADMIN + ApiConstants.ADMIN_USERS);

    List<User> users = adminService.getAllUsers();
    log.info("[OK] Found {} users", users.size());

    return ResponseEntity.ok(users);
  }

  /** Удаление юзера по id */
  @DeleteMapping(ApiConstants.ADMIN_USERS + "/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    log.info(
        "[DELETE] {}/{id} - deleting user {}",
        ApiConstants.API_ADMIN + ApiConstants.ADMIN_USERS,
        id);

    adminService.deleteUser(id);
    log.info("[OK] Deleted user {}", id);

    return ResponseEntity.noContent().build();
  }
}
