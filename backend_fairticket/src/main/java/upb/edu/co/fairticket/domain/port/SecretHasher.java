package upb.edu.co.fairticket.domain.port;

public interface SecretHasher {
    String hash(String rawSecret);
    boolean matches(String rawSecret, String hashedSecret);
}
