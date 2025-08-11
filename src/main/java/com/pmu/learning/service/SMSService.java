package com.pmu.learning.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SMSService {
    @Value("${twilio.account.ssid:}")
    private String twilioAccountSsid;

    @Value("${twilio.auth.token:}")
    private String twilioAuthToken;

    @Value("${twilio.number:}")
    private String twilioNumber;

    public void sendSMS(String phoneNumber, String message) {
        log.info("Account Info: \nTWILIO_ACCOUNT_SSID = {}\nTWILIO_AUTH_TOKEN = {}\nTWILIO_NUMBER = {}",
                twilioAccountSsid, twilioAuthToken, twilioNumber);
        if (twilioAccountSsid.isEmpty() || twilioAuthToken.isEmpty() || twilioNumber.isEmpty()) {
            log.error("Twilio configuration properties are missing or empty");
        }

        Twilio.init(twilioAccountSsid, twilioAuthToken);

        Message msg = Message.creator(new PhoneNumber(phoneNumber), new PhoneNumber(twilioNumber), message).create();

        log.info("MESSAGE SENT: " + msg.getStatus().toString());
    }
}