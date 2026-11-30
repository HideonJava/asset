package com.company.asset.modules.auth.service;

import com.company.asset.modules.auth.dto.LoginRequest;

import java.util.Map;

public interface AuthService {

    Map<String, Object> login(LoginRequest request);

    Map<String, Object> info();

    void logout();
}
