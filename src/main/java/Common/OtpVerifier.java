package Common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;

/**
 * Kiểm tra mã OTP có giới hạn thời gian hiệu lực và số lần nhập sai.
 *
 * <p>Trước đây OTP được so sánh trực tiếp, không hết hạn và cho thử vô hạn lần
 * (6 chữ số → có thể dò). Lớp này bổ sung:</p>
 * <ul>
 *   <li>Hết hạn sau {@code otp.ttl.minutes} phút (mặc định 5).</li>
 *   <li>Khoá sau {@code otp.max.attempts} lần sai (mặc định 5).</li>
 *   <li>So sánh constant-time.</li>
 * </ul>
 */
public final class OtpVerifier {

    public enum Result {
        OK, WRONG, EXPIRED, TOO_MANY_ATTEMPTS;

        /** Thông báo hiển thị cho người dùng. */
        public String message(int remaining) {
            switch (this) {
                case WRONG:
                    return "Mã xác thực không chính xác! Bạn còn " + remaining + " lần thử.";
                case EXPIRED:
                    return "Mã xác thực đã hết hạn. Vui lòng quay lại và yêu cầu mã mới.";
                case TOO_MANY_ATTEMPTS:
                    return "Bạn đã nhập sai quá số lần cho phép. Vui lòng yêu cầu mã mới.";
                default:
                    return "";
            }
        }
    }

    private final byte[] expected;
    private final Instant expiresAt;
    private final int maxAttempts;
    private int failedAttempts;

    public OtpVerifier(String expectedOtp) {
        this.expected = expectedOtp == null ? new byte[0] : expectedOtp.getBytes(StandardCharsets.UTF_8);
        this.expiresAt = Instant.now().plus(Duration.ofMinutes(ttlMinutes()));
        this.maxAttempts = Math.max(1, ConfigHelper.getInt("otp.max.attempts", 5));
    }

    public static int ttlMinutes() {
        return Math.max(1, ConfigHelper.getInt("otp.ttl.minutes", 5));
    }

    public synchronized Result verify(String input) {
        if (failedAttempts >= maxAttempts) {
            return Result.TOO_MANY_ATTEMPTS;
        }
        if (expected.length == 0 || Instant.now().isAfter(expiresAt)) {
            return Result.EXPIRED;
        }
        byte[] actual = input == null ? new byte[0] : input.trim().getBytes(StandardCharsets.UTF_8);
        if (MessageDigest.isEqual(expected, actual)) {
            return Result.OK;
        }
        failedAttempts++;
        return failedAttempts >= maxAttempts ? Result.TOO_MANY_ATTEMPTS : Result.WRONG;
    }

    public synchronized int remainingAttempts() {
        return Math.max(0, maxAttempts - failedAttempts);
    }
}
