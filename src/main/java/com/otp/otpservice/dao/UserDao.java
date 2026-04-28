package com.otp.otpservice.dao;

import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserDao extends JpaRepository<User, Long> {
  /** Поиск юзера по имени */
  Optional<User> findByUsername(String username);

  /** Проверяет, существует ли юзер с указанным именем */
  boolean existsByUsername(String username);

  /** Проверяет, существует ли юзер с указанной ролью */
  boolean existsByRole(Role role);

  /** Поиск всех юзеров по роли */
  List<User> findAllByRole(Role role);
}
