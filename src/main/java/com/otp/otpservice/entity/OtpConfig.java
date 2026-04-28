package com.otp.otpservice.entity;

import com.otp.otpservice.constant.BaseConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "otp_config")
public class OtpConfig {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "code_length", nullable = false)
  private Integer codeLength = BaseConstants.OTP_DEFAULT_LENGTH;

  @Column(name = "lifetime_seconds", nullable = false)
  private Integer lifetimeSeconds = BaseConstants.LIFETIME_DEFAULT_SECONDS;
}
