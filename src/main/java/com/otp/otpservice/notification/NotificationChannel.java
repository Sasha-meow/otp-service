package com.otp.otpservice.notification;

import com.otp.otpservice.entity.User;

public interface NotificationChannel {
  void send(User user, String code);

  String getChannelName();
}
