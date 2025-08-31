package com.mysite.sbb.Mail;

import java.util.UUID;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;

public class MailService {

    private JavaMailSender javaMailSender;

    public String sendTempPassword(String mail){
        String uuid = UUID.randomUUID().toString().substring(0,0);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("hr4454@gmail.com"); //실제 Gmail 주소로 변경
        message.setTo(mail);
        message.setSubject("SBB 임시 비밀번호 안내");
        message.setText("임시 비밀번호는 " + uuid + "입니다. ");
        javaMailSender.send(message);
        return uuid;
    }
}
