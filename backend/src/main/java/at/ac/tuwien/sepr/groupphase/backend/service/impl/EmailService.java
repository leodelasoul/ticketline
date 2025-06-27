package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
import jakarta.activation.DataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import java.lang.invoke.MethodHandles;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService implements IEmailService {

    private final JavaMailSender emailSender;
    private final IInvoiceService invoiceService;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    @Value("${spring.mail.username}")
    private String senderEmail;

    @Autowired
    public EmailService(JavaMailSender emailSender, IInvoiceService invoiceService, ReservationRepository reservationRepository, UserRepository userRepository, OrderRepository orderRepository) {
        this.emailSender = emailSender;
        this.invoiceService = invoiceService;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    private void sendEmail(String toEmail, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            emailSender.send(message);
        } catch (MailException e) {
            LOGGER.error("Mail Exception:" + e.getMessage());
        }
    }

    @Override
    @Async
    public void sendVerificationCodeEmail(UserCreateDto userData, String verificationCode) {
        LOGGER.debug("Sending verification code email for user: {} ", userData);
        String emailSubject = "User Registration Verification Link";
        String emailBody = String.format("Hello %s %s,\n\nPlease verify your account by clicking the link below:\n%s\n\nThank you for registering!",
            userData.getFirstName(), userData.getLastName(), verificationCode);
        this.sendEmail(userData.getEmail(), emailSubject, emailBody);
    }

    @Override
    @Async
    public void sendPasswordResetEmail(UserRegisterResponseDto user, String passwordResetLink, String tempPassword) {
        LOGGER.debug("Sending reset password email for user: {}", user);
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
    @Async
    public void sendUserCreateEmail(UserCreateDto userDto, String tempPassword) {
        LOGGER.debug("Sending user create email for user: {}", userDto);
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

    @Override
    @Async
    public void sendOrderConfirmationEmail(Order order) {
        LOGGER.debug("Sending order confirmation email for order: {}", order);
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(senderEmail);
            helper.setTo(order.getEmail());
            helper.setSubject("Order confirmation");
            String emailBody = "Dear " + order.getFirstName() + " " + order.getLastName() + ",\n"
                + "Thank you for purchasing tickets using our site\n"
                + "Invoice for your order can be found in attached documents.\n"
                + "We hope you will enjoy the event \n"
                + "TicketLine Team";
            helper.setText(emailBody);
            ImageDto invoice = invoiceService.getInvoice(order.getId());
            DataSource dataSource = new ByteArrayDataSource(invoice.getImage(), invoice.getMimeType());
            helper.addAttachment("invoice", dataSource);
            emailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (MailException e) {
            LOGGER.error("Mail Exception:" + e.getMessage());
        }
    }

    @Override
    @Async
    public void sendOrderCancellationEmail(long orderId) {
        LOGGER.debug("Sending order cancellation email for order: {}", orderId);
        Order order = orderRepository.findOrderById(orderId);
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(senderEmail);
            helper.setTo(order.getEmail());
            helper.setSubject("Confirmation of order cancellation");
            String emailBody = "Dear " + order.getFirstName() + " " + order.getLastName() + ",\n"
                + "We are sorry that you had to cancel your order.\n"
                + "Cancellation Invoice for your order can be found in attached documents.\n"
                + "We hope you will find new event to enjoy on our website \n"
                + "TicketLine Team";
            helper.setText(emailBody);
            ImageDto invoice = invoiceService.getCancellationInvoice(orderId);
            DataSource dataSource = new ByteArrayDataSource(invoice.getImage(), invoice.getMimeType());
            helper.addAttachment("cancellationInvoice", dataSource);
            emailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        } catch (MailException e) {
            LOGGER.error("Mail Exception:" + e.getMessage());
        }
    }

    @Override
    @Async
    public void sendReservationConfirmationEmail(long userId, long reservationNumber) {
        LOGGER.debug("Sending reservation confirmation email for user: {}, for reservation number: {}", userId, reservationNumber);
        User user = userRepository.findUserById(userId);
        List<Reservation> reservations = reservationRepository.findReservationsByUserAndNumber(user, reservationNumber);
        if (reservations.isEmpty()) {
            throw new NotFoundException("Reservations not found");
        }
        String emailSubject = "Reservation Confirmation";
        String emailBody = "Dear " + user.getFirstName() + " " + user.getLastName() + ",\n"
            + "We have received your reservation for following seats and performances: \n";
        for (Reservation reservation : reservations) {
            emailBody += " - " + "Performance: " + reservation.getPerformance().getEvent().getName() + " | "
                + reservation.getPerformance().getArtist().getName() + " \t Sector" + reservation.getSeat().getSector().getName();
            if (reservation.getSeat().getType() == SeatType.STANDING) {
                emailBody += " Standing \n";
            } else {
                emailBody += " Row: " + reservation.getSeat().getRowNumber() + " Number: " + reservation.getSeat().getColumnNumber() + "\n";
            }
        }
        emailBody += "Remember to buy your tickets online, or in venue register at least 30 minutes before event! \n"
            + "Thank you for reserving tickets using our site\n"
            + "We hope you will enjoy the event \n"
            + "TicketLine Team";
        this.sendEmail(user.getEmail(), emailSubject, emailBody);
    }
}
