package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.identityaccess.internal.application.command.ChangePasswordCommand;
import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.AuthenticatedSession;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.ChangePasswordUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.security.RefreshTokenCookieHelper;
import com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.request.ChangePasswordRequest;
import com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.response.AuthSessionResponse;
import com.arcoymetal.arcobackend.shared.infrastructure.security.AuthenticatedUserPrincipal;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class ChangePasswordController {

    private final ChangePasswordUseCase changePasswordUseCase;
    private final RefreshTokenCookieHelper refreshTokenCookieHelper;

    @PostMapping("/change-password")
    public ResponseEntity<AuthSessionResponse> changePassword(
            @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        AuthenticatedSession session = changePasswordUseCase.changePassword(
                new ChangePasswordCommand(
                        principal.userId(),
                        request.currentPassword(),
                        request.newPassword()
                )
        );
        ResponseCookie cookie = refreshTokenCookieHelper.buildRefreshTokenCookie(session.refreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthSessionResponse(
                        session.accessToken(),
                        session.expiresInSeconds(),
                        session.user()
                ));
    }
}
