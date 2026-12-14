package com.zivora.Controller;

import com.zivora.Response.AuthResponse;
import com.zivora.Response.LoginRequest;
import com.zivora.Response.SignUpRequest;
import com.zivora.Service.AuthService;
import com.zivora.domain.USER_ROLE;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> createUserHandler(@Valid @RequestBody SignUpRequest req) {
        return ResponseEntity.ok(createResponse(authService.createUser(req), "Registration successful."));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginUserHandler(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(createResponse(authService.loginUser(req), "Login successful."));
    }

    private AuthResponse createResponse(String jwt, String message) {
        AuthResponse response = new AuthResponse();
        response.setJwt(jwt);
        response.setMessage(message);
        response.setRole(USER_ROLE.ROLE_CUSTOMER);
        return response;
    }

}
