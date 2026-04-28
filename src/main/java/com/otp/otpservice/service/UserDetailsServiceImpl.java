package com.otp.otpservice.service;

import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.dao.UserDao;
import com.otp.otpservice.entity.User;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Вспомогательный метод, который связывает базу юзеров с Spring Security */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
  private final UserDao userDao;

  /** Загружает пользователя по имени */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user =
        userDao.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));

    return new org.springframework.security.core.userdetails.User(
        user.getUsername(),
        user.getPassword(),
        Collections.singletonList(
            new SimpleGrantedAuthority(BaseConstants.ROLE_PREFIX + user.getRole().name())));
  }
}
