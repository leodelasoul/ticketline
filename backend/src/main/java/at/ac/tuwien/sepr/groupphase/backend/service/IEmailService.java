package at.ac.tuwien.sepr.groupphase.backend.service;

public interface IEmailService {

    void sendEmail(String toEmail, String subject, String body);
}
