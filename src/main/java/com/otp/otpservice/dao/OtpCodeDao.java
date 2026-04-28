package com.otp.otpservice.dao;

import com.otp.otpservice.entity.OtpCode;
import com.otp.otpservice.enums.OtpStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpCodeDao extends JpaRepository<OtpCode, Long> {
  /** Находит OtpCode по коду, id операции и id юзера */
  Optional<OtpCode> findByCodeAndOperationIdAndUserId(String code, String operationId, Long userId);

  /** Находит все коды по статусу, у которых срок действия истёк */
  List<OtpCode> findByStatusAndExpiresAtBefore(OtpStatus status, LocalDateTime now);

  /** Удаляет все OtpCode-ы, принадлежащие указанному юзеру */
  void deleteByUserId(Long userId);
}
