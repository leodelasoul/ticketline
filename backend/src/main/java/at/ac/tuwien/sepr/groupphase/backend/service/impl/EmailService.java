package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService implements IEmailService {

    @Autowired
    private JavaMailSender emailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${spring.mail.username}")
    private String recipientEmail;

    private void sendEmail(String toEmail, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);
        emailSender.send(message);
    }

    public void sendVerificationCodeEmail(UserCreateDto userData, String verificationCode) {
        String emailSubject = "User Registration Verification Link";
        String emailBody = String.format("Hello %s %s,\n\nPlease verify your account by clicking the link below:\n%s\n\nThank you for registering!",
            userData.getFirstName(), userData.getLastName(), verificationCode);
        //TODO userDto.getEmail()
        this.sendEmail(this.recipientEmail, emailSubject, emailBody);
    }


    public void sendUserCreateEmail(UserCreateDto userDto, String tempPassword) {
        String emailSubject = "User Create By Admin";
        String emailBody = String.format(
            "Hello %s %s,\n\n"
                + "Your account has been successfully created.\n\n"
                + "Here are your account details:\n"
                + "- Username: %s\n"
                + "- Temporary Password: %s\n\n"
                + "For security reasons, we recommend changing your password immediately after first login\n"
                + "Best regards,\n"
                + "Ticketline",
            userDto.getFirstName(),
            userDto.getLastName(),
            userDto.getEmail(),
            tempPassword
        );
        //TODO userDto.getEmail()
        this.sendEmail(this.recipientEmail, emailSubject, emailBody);
    }
}
