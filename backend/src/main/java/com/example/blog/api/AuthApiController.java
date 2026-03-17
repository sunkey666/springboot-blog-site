package com.example.blog.api;

import com.example.blog.model.UserAccount;
import com.example.blog.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthService authService;
    private final SessionUserSupport sessionUserSupport;

    public AuthApiController(AuthService authService, SessionUserSupport sessionUserSupport) {
        this.authService = authService;
        this.sessionUserSupport = sessionUserSupport;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserInfoResponse register(@Valid @RequestBody AuthRegisterRequest request, HttpSession session) {
        UserAccount user = authService.register(request);
        session.setAttribute(SessionUserSupport.SESSION_KEY, user.getId());
        return toResponse(user);
    }

    @PostMapping("/login")
    public UserInfoResponse login(@Valid @RequestBody AuthLoginRequest request, HttpSession session) {
        UserAccount user = authService.login(request);
        session.setAttribute(SessionUserSupport.SESSION_KEY, user.getId());
        return toResponse(user);
    }

    @GetMapping("/me")
    public UserInfoResponse me(HttpSession session) {
        Long userId = sessionUserSupport.requiredUserId(session);
        return toResponse(authService.findById(userId));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        session.invalidate();
    }

    private UserInfoResponse toResponse(UserAccount user) {
        return new UserInfoResponse(user.getId(), user.getUsername(), user.getDisplayName(), user.getCreatedAt());
    }
}
