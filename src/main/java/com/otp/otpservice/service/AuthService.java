package com.otp.otpservice.service;

import com.otp.otpservice.dao.UserDao;
import com.otp.otpservice.dto.RegisterRequest;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Сервис для работы с авторизацией */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
  private final UserDao userDao;
  private final PasswordEncoder passwordEncoder;

  public User register(RegisterRequest request) {
    String username = request.getUsername();

    if (userDao.existsByUsername(username)) {
      log.warn("Username '{}' already in use", username);
      throw new RuntimeException("Username is already in use");
    }

    // админ может быть только один
    Role role = userDao.existsByRole(Role.ADMIN) ? Role.USER : Role.ADMIN;

    User user = new User();
    user.setUsername(username);
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setRole(role);
    user.setEmail(request.getEmail());
    user.setPhone(request.getPhone());
    user.setTelegram(request.getTelegram());

    return userDao.save(user);
  }
}
