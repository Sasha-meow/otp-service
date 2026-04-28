package com.otp.otpservice.notification.file;

import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.Channel;
import com.otp.otpservice.notification.NotificationChannel;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Класс выгрузки в файл */
@Slf4j
@Component
public class FileChannel implements NotificationChannel {

  private static final String FILE_PATH = "otp_codes.txt";

  @Override
  public void send(User user, String code) {
    try {
      Path path = Paths.get(FILE_PATH);

      if (!Files.exists(path)) {
        Files.createFile(path);
      }

      try (FileWriter fw = new FileWriter(path.toFile(), true);
          PrintWriter pw = new PrintWriter(fw)) {

        String timestamp =
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        pw.printf("[%s] %s%s%n", timestamp, BaseConstants.MESSAGE, code);

        log.info("OTP saved in file: {}", FILE_PATH);
      }
    } catch (IOException error) {
      log.error("Error saving in file: {}", error.getMessage());
      throw new RuntimeException("Error saving in file", error);
    }
  }

  @Override
  public String getChannelName() {
    return Channel.FILE.name();
  }
}
