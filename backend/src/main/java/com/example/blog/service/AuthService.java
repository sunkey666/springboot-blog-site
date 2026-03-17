package com.example.blog.service;

import com.example.blog.api.AuthLoginRequest;
import com.example.blog.api.AuthRegisterRequest;
import com.example.blog.api.UnauthorizedException;
import com.example.blog.model.UserAccount;
import com.example.blog.repository.UserAccountRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount register(AuthRegisterRequest request) {
        String username = request.getUsername().trim();
        if (userAccountRepository.findByUsername(username).isPresent()) {
            throw new IllegalStateException("用户名已存在");
        }

        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword().trim()));
        user.setDisplayName(resolveDisplayName(request));
        return userAccountRepository.save(user);
    }

    public UserAccount login(AuthLoginRequest request) {
        UserAccount user = userAccountRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new UnauthorizedException("用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword().trim(), user.getPasswordHash())) {
            throw new UnauthorizedException("用户名或密码错误");
        }
        return user;
    }

    public UserAccount findById(Long id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new UnauthorizedException("登录状态已失效"));
    }

    private String resolveDisplayName(AuthRegisterRequest request) {
        if (request.getDisplayName() == null || request.getDisplayName().isBlank()) {
            return request.getUsername().trim();
        }
        return request.getDisplayName().trim();
    }
}
