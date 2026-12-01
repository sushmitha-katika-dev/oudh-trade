package com.oudhtrade.service;

import com.oudhtrade.dto.request.LoginRequest;
import com.oudhtrade.dto.request.RegisterRequest;
import com.oudhtrade.dto.response.LoginResponse;
import com.oudhtrade.dto.response.UserResponse;
import com.oudhtrade.entity.User;
import java.util.List;

public interface UserService {
    LoginResponse login(LoginRequest request);
    LoginResponse register(RegisterRequest request);
    UserResponse getCurrentProfile();
    void logout(String bearerToken);
    User getCurrentAuthenticatedUser();
    List<UserResponse> listUsers();
    UserResponse toUserResponse(User user);
}
