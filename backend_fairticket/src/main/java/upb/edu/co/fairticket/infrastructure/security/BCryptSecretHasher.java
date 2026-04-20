package upb.edu.co.fairticket.infrastructure.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import upb.edu.co.fairticket.domain.port.SecretHasher;

@Component
public class BCryptSecretHasher implements SecretHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(String rawSecret) {
        return encoder.encode(rawSecret);
    }

    @Override
    public boolean matches(String rawSecret, String hashedSecret) {
        return encoder.matches(rawSecret, hashedSecret);
    }
}
