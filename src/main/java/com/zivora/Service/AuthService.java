package com.zivora.Service;

import com.zivora.Response.SignUpRequest;
import com.zivora.Response.LoginRequest;

public interface AuthService {

    String createUser(SignUpRequest req);

    String loginUser(LoginRequest req);
}
