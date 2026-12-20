package Common;

import java.security.SecureRandom;
import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Gửi email OTP qua Gmail SMTP. Tài khoản/App Password lấy từ cấu hình
 * {@code mail.smtp.user} và {@code mail.smtp.password}.
 */
public final class EmailService {

    /** Mục đích gửi OTP — quyết định tiêu đề và nội dung email. */
    public enum Purpose {
        REGISTER("Mã xác thực đăng ký tài khoản", "đăng ký tài khoản"),
        RESET_PASSWORD("Mã xác thực đặt lại mật khẩu", "đặt lại mật khẩu");

        final String subject;
        final String action;

        Purpose(String subject, String action) {
            this.subject = subject;
            this.action = action;
        }
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    private EmailService() {
    }

    /** Giữ tương thích với code cũ: mặc định là OTP đăng ký. */
    public static boolean sendOTP(String toEmail, String otp) {
        return sendOTP(toEmail, otp, Purpose.REGISTER);
    }

    /**
     * Gửi email chứa mã OTP.
     *
     * @return {@code true} nếu gửi thành công
     */
    public static boolean sendOTP(String toEmail, String otp, Purpose purpose) {
        String user = ConfigHelper.getProperty("mail.smtp.user");
        String password = ConfigHelper.getProperty("mail.smtp.password");
        if (!ConfigHelper.isSet("mail.smtp.user") || password == null || password.isEmpty()) {
            System.err.println("[Email] Chưa cấu hình mail.smtp.user / mail.smtp.password.");
            return false;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", ConfigHelper.getProperty("mail.smtp.host", "smtp.gmail.com"));
        props.put("mail.smtp.port", ConfigHelper.getProperty("mail.smtp.port", "587"));
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(user));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            ((MimeMessage) message).setSubject(purpose.subject, "UTF-8");

            int ttl = OtpVerifier.ttlMinutes();
            String body = "Xin chào,\n\n"
                    + "Bạn vừa yêu cầu " + purpose.action + ". Mã xác thực (OTP) của bạn là:\n\n"
                    + "    " + otp + "\n\n"
                    + "Mã có hiệu lực trong " + ttl + " phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.\n"
                    + "Nếu bạn không thực hiện yêu cầu này, hãy bỏ qua email.\n\n"
                    + "Trân trọng.";
            ((MimeMessage) message).setText(body, "UTF-8");

            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            System.err.println("[Email] Gửi OTP thất bại tới " + toEmail + ": " + e.getMessage());
            return false;
        }
    }

    /** Sinh mã OTP 6 chữ số bằng bộ sinh số ngẫu nhiên an toàn mật mã. */
    public static String generateOTP() {
        return String.valueOf(100000 + RANDOM.nextInt(900000));
    }
}
