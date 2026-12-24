
package sarurasoko.service;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class ResendEmailService {

    private static final String DISPLAY_NAME =
            "SARURASOKO | HarvestBridge";

    private final JavaMailSender mailSender;
    private final String senderEmail;

    public ResendEmailService(
            JavaMailSender mailSender,
            @Value("${sarurasoko.mail.from}") String senderEmail) {

        this.mailSender = mailSender;
        this.senderEmail = senderEmail;
    }

    // SEND A PASSWORD RESET EMAIL THROUGH GMAIL
    public void sendPasswordResetEmail(
            String recipientEmail,
            String resetLink) {

        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Recipient email address is required.");
        }

        boolean isLocalDevelopmentLink =
                resetLink != null
                && (resetLink.startsWith("http://localhost:")
                    || resetLink.startsWith("http://127.0.0.1:"));

        boolean isSecureProductionLink =
                resetLink != null
                && resetLink.startsWith("https://");

        if (!isLocalDevelopmentLink && !isSecureProductionLink) {
            throw new IllegalArgumentException(
                    "Password reset links must use HTTPS, except for localhost development.");
        }

        String subject = "Reset Your SARURASOKO Password";

        String text = """
                SARURASOKO | HarvestBridge

                We received a request to reset your password.

                Use the link below to choose a new password:

                %s

                This link expires in 30 minutes and can only be used once.

                If you did not request this change, you can ignore this email.

                Growing Together.
                """.formatted(resetLink);

        String html = buildPasswordResetHtml(resetLink);

        try {

            MimeMessage message = mailSender.createMimeMessage();

       MimeMessageHelper helper = new MimeMessageHelper(
        message,
        true,
        StandardCharsets.UTF_8.name());     

            helper.setFrom(senderEmail, DISPLAY_NAME);
            helper.setTo(recipientEmail.trim());
            helper.setSubject(subject);
            helper.setText(text, html);

            mailSender.send(message);

        } catch (MessagingException | UnsupportedEncodingException exception) {

            throw new IllegalStateException(
                    "Unable to prepare the password reset email.",
                    exception);

        } catch (MailException exception) {

            throw new IllegalStateException(
                    "Unable to send the password reset email through Gmail.",
                    exception);
        }
    }

    // BUILD THE BRANDED HTML EMAIL
    private String buildPasswordResetHtml(String resetLink) {

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">
                    <title>Reset Your Password</title>
                </head>

                <body style="
                    margin: 0;
                    padding: 30px 15px;
                    background-color: #f3f7f2;
                    font-family: Arial, Helvetica, sans-serif;
                    color: #26352b;
                ">

                    <div style="
                        max-width: 560px;
                        margin: auto;
                        background-color: #ffffff;
                        border-radius: 12px;
                        overflow: hidden;
                        border: 1px solid #e3ebe2;
                    ">

                        <div style="
                            background-color: #176b3a;
                            padding: 30px 25px;
                            text-align: center;
                            color: #ffffff;
                        ">
                            <h1 style="
                                margin: 0;
                                font-size: 25px;
                                letter-spacing: 1px;
                            ">
                                SARURASOKO
                            </h1>

                            <p style="
                                margin: 8px 0 0;
                                font-size: 13px;
                            ">
                                HARVESTBRIDGE | Growing Together
                            </p>
                        </div>

                        <div style="
                            padding: 35px 30px;
                            text-align: center;
                        ">

                            <h2 style="
                                color: #176b3a;
                                margin-top: 0;
                            ">
                                Reset Your Password
                            </h2>

                            <p style="
                                font-size: 15px;
                                line-height: 1.7;
                            ">
                                We received a request to reset the
                                password associated with your
                                SARURASOKO account.
                            </p>

                            <p style="
                                font-size: 15px;
                                line-height: 1.7;
                            ">
                                Click the button below to create
                                a new password.
                            </p>

                            <div style="margin: 30px 0;">
                                <a href="%s" style="
                                    display: inline-block;
                                    padding: 15px 28px;
                                    background-color: #176b3a;
                                    color: #ffffff;
                                    text-decoration: none;
                                    font-weight: bold;
                                    border-radius: 7px;
                                ">
                                    RESET MY PASSWORD
                                </a>
                            </div>

                            <p style="
                                font-size: 13px;
                                line-height: 1.7;
                                color: #657268;
                            ">
                                This link expires in 30 minutes
                                and can only be used once.
                            </p>

                            <p style="
                                font-size: 13px;
                                line-height: 1.7;
                                color: #657268;
                            ">
                                If you did not request a password
                                reset, you can safely ignore
                                this email.
                            </p>

                            <p style="
                                margin-top: 30px;
                                font-size: 13px;
                                color: #176b3a;
                                font-weight: bold;
                            ">
                                Where Harvests Meet Opportunities.
                            </p>

                        </div>

                        <div style="
                            padding: 18px;
                            background-color: #f3f7f2;
                            text-align: center;
                            font-size: 12px;
                            color: #718075;
                        ">
                            SARURASOKO | HarvestBridge
                        </div>

                    </div>

                </body>
                </html>
                """.formatted(resetLink);
    }
}
