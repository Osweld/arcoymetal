package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.controller;

import java.time.Instant;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcoymetal.arcobackend.identityaccess.internal.application.dto.AuthenticatedSession;
import com.arcoymetal.arcobackend.identityaccess.internal.application.port.in.RefreshSessionUseCase;
import com.arcoymetal.arcobackend.identityaccess.internal.domain.exception.InvalidRefreshTokenException;
import com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.security.RefreshTokenCookieHelper;
import com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.web.response.AuthSessionResponse;
import com.arcoymetal.arcobackend.shared.infrastructure.web.exception.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class RefreshTokenController {

    private final RefreshSessionUseCase refreshSessionUseCase;
    private final RefreshTokenCookieHelper refreshTokenCookieHelper;

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request) {
        String refreshToken = refreshTokenCookieHelper.extractRefreshToken(request);
        try {
            AuthenticatedSession session = refreshSessionUseCase.refresh(refreshToken);
            ResponseCookie cookie = refreshTokenCookieHelper.buildRefreshTokenCookie(session.refreshToken());

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(new AuthSessionResponse(
                            session.accessToken(),
                            session.expiresInSeconds(),
                            session.user()
                    ));
        } catch (InvalidRefreshTokenException ex) {
            ResponseCookie clearCookie = refreshTokenCookieHelper.buildClearCookie();
            ApiErrorResponse error = new ApiErrorResponse(
                    Instant.now(),
                    HttpStatus.UNAUTHORIZED.value(),
                    ex.getMessage(),
                    null
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                    .body(error);
        }
    }
}
