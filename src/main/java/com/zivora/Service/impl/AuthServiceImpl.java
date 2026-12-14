package com.zivora.Service.impl;

import com.zivora.Repository.UserRepository;
import com.zivora.Response.LoginRequest;
import com.zivora.Response.SignUpRequest;
import com.zivora.Service.AuthService;
import com.zivora.config.JwtProvider;
import com.zivora.domain.USER_ROLE;
import com.zivora.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private  final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;


    @Override
    public String createUser(SignUpRequest req) {
        String email = normalizeEmail(req.getEmail());
        if (userRepository.findByEmail(email) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        User user = new User();
        user.setEmail(email);
        user.setFullName(req.getFullName().trim());
        user.setRole(USER_ROLE.ROLE_CUSTOMER);
        user.setMobile(req.getMobile() == null ? "" : req.getMobile().trim());
        user.setPassword(passwordEncoder.encode(req.getPassword()));

        user = userRepository.save(user);

        return createToken(user);
    }

    @Override
    public String loginUser(LoginRequest req) {
        User user = userRepository.findByEmail(normalizeEmail(req.getEmail()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        return createToken(user);
    }

    private String createToken(User user) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(user.getRole().toString()));

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(), null, authorities
        );
        return jwtProvider.generateToken(authentication);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
