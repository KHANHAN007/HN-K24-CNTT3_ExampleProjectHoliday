package com.cinemabooking.controller;

import com.cinemabooking.service.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TestMailController {

    private final MailService mailService;

    @GetMapping("/test-mail")
    public String testMail() {
        mailService.sendMail(
                "khanhanke@gmail.com",
                "Test Spring Boot",
                "Hello từ Cinema Booking"
        );

        return "Mail sent";
    }
}