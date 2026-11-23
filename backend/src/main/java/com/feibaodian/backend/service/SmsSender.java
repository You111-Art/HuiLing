package com.feibaodian.backend.service;

public interface SmsSender {
    void checkConfigured();
    void send(String phone, String code);
}
