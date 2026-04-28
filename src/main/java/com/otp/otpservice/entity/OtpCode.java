package com.otp.otpservice.entity;

import com.otp.otpservice.enums.OtpStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "otp_codes")
public class OtpCode {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String code;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Column(name = "operation_id")
  private String operationId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OtpStatus status;

  @Column(name = "expires_at", nullable = false)
  private LocalDateTime expiresAt;
}
