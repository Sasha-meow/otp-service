package com.otp.otpservice.notification.sms;

import com.otp.otpservice.constant.BaseConstants;
import com.otp.otpservice.entity.User;
import com.otp.otpservice.enums.Channel;
import com.otp.otpservice.notification.NotificationChannel;
import lombok.extern.slf4j.Slf4j;
import org.jsmpp.bean.Alphabet;
import org.jsmpp.bean.BindType;
import org.jsmpp.bean.ESMClass;
import org.jsmpp.bean.GeneralDataCoding;
import org.jsmpp.bean.NumberingPlanIndicator;
import org.jsmpp.bean.RegisteredDelivery;
import org.jsmpp.bean.SMSCDeliveryReceipt;
import org.jsmpp.bean.TypeOfNumber;
import org.jsmpp.session.BindParameter;
import org.jsmpp.session.SMPPSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Класс отправки sms */
@Slf4j
@Component
public class SmsChannel implements NotificationChannel {

  @Value("${smpp.host}")
  private String host;

  @Value("${smpp.port}")
  private Integer port;

  @Value("${smpp.system-id}")
  private String systemId;

  @Value("${smpp.password}")
  private String password;

  @Value("${smpp.source-addr}")
  private String sourceAddress;

  @Override
  public void send(User user, String code) {
    SMPPSession session = new SMPPSession();

    String phoneNumber = user.getPhone();

    if (phoneNumber == null) {
      log.warn("User {} has no phone", user.getUsername());
      throw new RuntimeException("Phone number is null");
    }

    try {
      BindParameter bindParameter =
          new BindParameter(
              BindType.BIND_TX,
              systemId,
              password,
              BaseConstants.OTP_TYPE,
              TypeOfNumber.UNKNOWN,
              NumberingPlanIndicator.UNKNOWN,
              null);

      session.connectAndBind(host, port, bindParameter);

      String cleanNumber = phoneNumber.replaceAll("[^0-9]", "");
      String message = BaseConstants.MESSAGE + code;
      byte[] messageBytes = message.getBytes();

      session.submitShortMessage(
          BaseConstants.OTP_TYPE,
          TypeOfNumber.UNKNOWN,
          NumberingPlanIndicator.UNKNOWN,
          sourceAddress,
          TypeOfNumber.UNKNOWN,
          NumberingPlanIndicator.UNKNOWN,
          cleanNumber,
          new ESMClass(),
          (byte) 0,
          (byte) 1,
          null,
          null,
          new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT),
          (byte) 0,
          new GeneralDataCoding(Alphabet.ALPHA_DEFAULT),
          (byte) 0,
          messageBytes);

      log.info("SMS Notification Sent to {}", phoneNumber);
    } catch (Exception error) {
      log.error("Error sending SMS to {}", phoneNumber, error);
    } finally {
      if (session.getSessionState().isBound()) {
        try {
          session.unbindAndClose();
          log.info("SMS Notification Unbound");
        } catch (Exception e) {
          log.error("Error unbinding SMS notification", e);
        }
      }
    }
  }

  @Override
  public String getChannelName() {
    return Channel.SMS.name();
  }
}
