package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterResponseDto;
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

    private void sendEmail(String toEmail, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);
        emailSender.send(message);
    }

    @Override
    public void sendVerificationCodeEmail(UserCreateDto userData, String verificationCode) {
        String emailSubject = "User Registration Verification Link";
        String emailBody = String.format("Hello %s %s,\n\nPlease verify your account by clicking the link below:\n%s\n\nThank you for registering!",
            userData.getFirstName(), userData.getLastName(), verificationCode);
        this.sendEmail(userData.getEmail(), emailSubject, emailBody);
    }

    @Override
    public void sendPasswordResetEmail(UserRegisterResponseDto user, String passwordResetLink, String tempPassword) {
        String emailSubject = "User Password Reset Link";
        String emailBody = String.format("Hello %s %s,\n\nPlease verify the password link by clicking the link below:\n%s\n"
                + "By clicking this link a temporal password has been created for you as such: \n"
                + tempPassword
                + "\nPlease change it immediately under 'Account' to your liking"
                + "\nThank you for participation!"
                + "\n\nBest regards,\n"
                + "Ticketline",
            user.getFirstName(), user.getLastName(), passwordResetLink);
        this.sendEmail(user.getEmail(), emailSubject, emailBody);

    }

    @Override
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
        this.sendEmail(userDto.getEmail(), emailSubject, emailBody);
    }
}
