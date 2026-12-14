package com.zivora.Service.impl;

import com.zivora.Repository.UserRepository;
import com.zivora.Response.LoginRequest;
import com.zivora.Response.SignUpRequest;
import com.zivora.config.JwtProvider;
import com.zivora.domain.USER_ROLE;
import com.zivora.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtProvider jwtProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void signupHashesPasswordAndCreatesCart() {
        SignUpRequest request = new SignUpRequest();
        request.setFullName("  Casey Customer  ");
        request.setEmail("Casey@Example.com");
        request.setPassword("a-secure-password");
        request.setMobile("555-0100");

        when(userRepository.findByEmail("casey@example.com")).thenReturn(null);
        when(passwordEncoder.encode("a-secure-password")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtProvider.generateToken(any(Authentication.class))).thenReturn("signed-token");

        assertEquals("signed-token", authService.createUser(request));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("Casey Customer", userCaptor.getValue().getFullName());
        assertEquals("hashed-password", userCaptor.getValue().getPassword());
        assertEquals(USER_ROLE.ROLE_CUSTOMER, userCaptor.getValue().getRole());

    }

    @Test
    void loginRejectsInvalidPassword() {
        User user = new User();
        user.setEmail("casey@example.com");
        user.setPassword("hashed-password");
        when(userRepository.findByEmail("casey@example.com")).thenReturn(user);
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        LoginRequest request = new LoginRequest();
        request.setEmail("Casey@Example.com");
        request.setPassword("wrong-password");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.loginUser(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }
}
