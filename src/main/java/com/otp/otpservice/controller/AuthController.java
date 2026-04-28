package com.otp.otpservice.controller;

import com.otp.otpservice.constant.ApiConstants;
import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.dto.AuthRequest;
import com.otp.otpservice.dto.AuthResponse;
import com.otp.otpservice.dto.RegisterRequest;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.service.AuthService;
import com.otp.otpservice.service.UserDetailsServiceImpl;
import com.otp.otpservice.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Контроллер для авторизации и регистрации. Доступны без токена */
@Slf4j
@RestController
@RequestMapping(ApiConstants.API_AUTH)
@RequiredArgsConstructor
public class AuthController {
  private final AuthService authService;
  private final JwtUtil jwtUtil;
  private final AuthenticationManager authenticationManager;
  private final UserDetailsServiceImpl userDetailsService;

  /** Регистрация нового юзера. Первый зарегистрированный юзер автоматически становится админом */
  @PostMapping(ApiConstants.AUTH_REGISTER)
  public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
    log.info(
        "[POST] {} - username={}",
        ApiConstants.API_AUTH + ApiConstants.AUTH_REGISTER,
        request.getUsername());

    User user = authService.register(request);
    String username = user.getUsername();
    String role = user.getRole().name();

    String token = jwtUtil.generateToken(username, role);
    log.info("[OK] User registered: username={}, role={}", username, role);

    return ResponseEntity.ok(new AuthResponse(token, username, role));
  }

  /** Авторизация юзера */
  @PostMapping(ApiConstants.AUTH_LOGIN)
  public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
    log.info(
        "[POST] {} - username {}",
        ApiConstants.API_AUTH + ApiConstants.AUTH_LOGIN,
        request.getUsername());

    // Аутентификация через Spring Security
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

    UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
    String username = userDetails.getUsername();
    String role =
        userDetails
            .getAuthorities()
            .iterator()
            .next()
            .getAuthority()
            .replace(BaseConstants.ROLE_PREFIX, "");

    String token = jwtUtil.generateToken(username, role);
    log.info("[OK] User logged in: username={}, role={}", username, role);

    return ResponseEntity.ok(new AuthResponse(token, username, role));
  }
}
