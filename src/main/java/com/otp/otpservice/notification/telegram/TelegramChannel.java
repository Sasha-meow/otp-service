package com.otp.otpservice.notification.telegram;

import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.Channel;
import com.otp.otpservice.notification.NotificationChannel;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Класс отправки в Telegram бот */
@Slf4j
@Component
public class TelegramChannel implements NotificationChannel {
  @Value("${telegram.bot.token}")
  private String botToken;

  @Override
  public void send(User user, String code) {
    String message = BaseConstants.MESSAGE + code;
    String chatId = user.getTelegram();

    if (chatId == null) {
      log.warn("User {} has no telegram chatId", user.getUsername());
      throw new RuntimeException("Telegram chatId is null");
    }

    String url =
        String.format(
            "https://api.telegram.org/bot%s/sendMessage?chat_id=%s&text=%s",
            botToken, chatId, urlEncode(message));

    sendTelegramRequest(url);
  }

  private void sendTelegramRequest(String url) {
    HttpClient httpClient = HttpClient.newHttpClient();

    HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

    try {
      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());

      int statusCode = response.statusCode();
      if (statusCode != BaseConstants.SUCCESS_CODE_STATUS) {
        log.error("Telegram API error. Status code: {}", statusCode);
      } else {
        log.info("Telegram message sent successfully");
      }
    } catch (InterruptedException e) {
      log.error("Error sending Telegram message: {}", e.getMessage(), e);
      Thread.currentThread().interrupt();
    } catch (IOException e) {
      log.error("Error sending Telegram message: {}", e.getMessage(), e);
    }
  }

  private static String urlEncode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8);
  }

  @Override
  public String getChannelName() {
    return Channel.TELEGRAM.name();
  }
}
