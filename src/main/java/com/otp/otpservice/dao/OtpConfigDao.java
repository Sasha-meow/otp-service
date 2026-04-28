package com.otp.otpservice.dao;

import com.otp.otpservice.entity.OtpConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpConfigDao extends JpaRepository<OtpConfig, Long> {
  /** Возвращает первый найденный в отсортированном списке конфиг (он всего 1) */
  OtpConfig findFirstByOrderByIdDesc();
}
