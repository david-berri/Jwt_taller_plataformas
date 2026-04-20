package upb.edu.co.fairticket.domain.usecase.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import upb.edu.co.fairticket.domain.model.User;
import upb.edu.co.fairticket.domain.model.valueobjects.Email;
import upb.edu.co.fairticket.domain.port.SecretHasher;
import upb.edu.co.fairticket.domain.port.UserRepository;
import upb.edu.co.fairticket.domain.exception.DomainException;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SecretHasher secretHasher;

    @InjectMocks
    private RegisterUserUseCase registerUserUseCase;

    @ParameterizedTest
    @CsvSource({
        "Carlos Vives, carlos.vives@santamarta.com, secret1",
        "Shakira, shakira@barranquilla.com, secret2",
        "Maluma, maluma@medellin.com, secret3"
    })
    void testRegisterMultipleBuyersSuccess(String name, String emailStr, String password) {
        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.empty());
        when(secretHasher.hash(anyString())).thenReturn("HASHED");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArguments()[0]);

        User result = registerUserUseCase.registerBuyer(name, emailStr, password);

        assertNotNull(result);
        assertTrue(result.isBuyer());
        assertEquals(name, result.getName());
        assertEquals(emailStr, result.getEmail().value());
        assertEquals("HASHED", result.getPasswordHash());
        verify(userRepository).save(any(User.class));
    }

    @ParameterizedTest
    @CsvSource({
        "J Balvin, jose@vibras.com, password1",
        "Julio Correal, julio@rockalparque.com, password2"
    })
    void testRegisterMultipleOrganizersSuccess(String name, String emailStr, String password) {
        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.empty());
        when(secretHasher.hash(anyString())).thenReturn("HASHED");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArguments()[0]);

        User result = registerUserUseCase.registerOrganizer(name, emailStr, password);

        assertNotNull(result);
        assertTrue(result.isOrganizer());
        assertEquals(name, result.getName());
    }

    @Test
    void testRegisterBuyerDuplicateEmailThrowsException() {
        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.of(User.createBuyer("Existing", new Email("falcao@santamarta.com"))));

        DomainException exception = assertThrows(DomainException.class,
            () -> registerUserUseCase.registerBuyer("Radamel Falcao", "falcao@santamarta.com", "secret"));

        assertTrue(exception.getMessage().contains("Email already registered"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void testRegisterOrganizerDuplicateEmailThrowsException() {
        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.of(User.createBuyer("Existing", new Email("goyo@chocquibtown.com"))));

        assertThrows(DomainException.class,
            () -> registerUserUseCase.registerOrganizer("Goyo", "goyo@chocquibtown.com", "secret"));
    }
}
