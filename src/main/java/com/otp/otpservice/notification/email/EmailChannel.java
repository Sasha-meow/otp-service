package com.otp.otpservice.notification.email;

import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.Channel;
import com.otp.otpservice.notification.NotificationChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Класс отправки Email */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailChannel implements NotificationChannel {
  private final JavaMailSender mailSender;

  @Value("${spring.mail.username}")
  private String fromEmail;

  @Override
  public void send(User user, String code) {
    String toEmail = user.getEmail();

    if (toEmail == null) {
      log.warn("User {} has no email", user.getUsername());
      throw new RuntimeException("Email is null");
    }

    SimpleMailMessage message = new SimpleMailMessage();
    message.setFrom(fromEmail);
    message.setTo(toEmail);
    message.setSubject("OTP Service");
    message.setText(BaseConstants.MESSAGE + code);

    mailSender.send(message);
    log.info("Sending email to {} with code {}", toEmail, code);
  }

  @Override
  public String getChannelName() {
    return Channel.EMAIL.name();
  }
}
