package com.otp.otpservice.config;

import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Фильтр для аутентификации запросов. Проверяет наличие и валидность токена, устанавливает
 * аутентификацию в контекст Spring Security.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
  private final JwtUtil jwtUtil;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String authHeader = request.getHeader("Authorization");
    String bearerName = "Bearer ";

    if (authHeader != null && authHeader.startsWith(bearerName)) {
      String token = authHeader.substring(bearerName.length());

      if (!jwtUtil.validateToken(token)) {
        log.warn("Bearer Token is invalid");
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        return;
      }

      String username = jwtUtil.getUsernameFromToken(token);
      String role = jwtUtil.getRoleFromToken(token);

      log.info("User authenticated: {}, role: {}", username, role);

      UserDetails userDetails =
          User.builder()
              .username(username)
              .password("")
              .authorities(() -> BaseConstants.ROLE_PREFIX + role)
              .build();

      // Установка аутентификации в контекст
      UsernamePasswordAuthenticationToken authentication =
          new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

      SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    filterChain.doFilter(request, response);
  }
}
