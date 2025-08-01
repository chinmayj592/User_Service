package com.example.user_service.dtos;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendEmailEventDto {
    private String email;
    private String body;
    private String subject;

//    public SendEmailEventDto(String email, String subject, String body) {
//        this.email = email;
//        this.subject = subject;
//        this.body = body;
//    }
}
