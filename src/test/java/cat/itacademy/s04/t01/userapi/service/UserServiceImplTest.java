package cat.itacademy.s04.t01.userapi.service;

import cat.itacademy.s04.t01.userapi.exceptions.EmailAlreadyExists;
import cat.itacademy.s04.t01.userapi.model.User;
import cat.itacademy.s04.t01.userapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createUser_shouldThrowExceptionWhenEmailAlreadyExists() {

        // GIVEN
        User user = new User("Ada Lovelace", "ada@example.com");

        // WHEN
        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(true);

        // THEN
        assertThrows(
                EmailAlreadyExists.class,
                () -> userService.createUser(user)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_shouldGenerateUUIDAndSaveUser() {

        User user = new User("Ada Lovelace", "ada@example.com");

        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.createUser(user);

        assertNotNull(savedUser.getId());

        assertEquals("Ada Lovelace", savedUser.getName());
        assertEquals("ada@example.com", savedUser.getEmail());

        verify(userRepository, times(1)).save(any(User.class));
    }
}