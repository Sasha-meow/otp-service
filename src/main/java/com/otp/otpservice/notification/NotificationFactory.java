package com.otp.otpservice.notification;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Фабрика для получения канала уведомлений по его имени */
@Component
public class NotificationFactory {
  private final Map<String, NotificationChannel> channels;

  public NotificationFactory(List<NotificationChannel> channelList) {
    this.channels =
        channelList.stream()
            .collect(
                Collectors.toMap(
                    channel -> channel.getChannelName().toLowerCase(), Function.identity()));
  }

  public NotificationChannel getChannel(String channelName) {
    NotificationChannel channel = channels.get(channelName.toLowerCase());

    if (channel == null) {
      throw new IllegalStateException("No channel found with name " + channelName);
    }

    return channel;
  }
}
