package com.phenikaa.cse702051.medbook.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.phenikaa.cse702051.medbook.config.JwtAuthenticationFilter;
import com.phenikaa.cse702051.medbook.config.JwtUtil.JwtClaims;
import com.phenikaa.cse702051.medbook.exception.UnauthorizedException;
import com.phenikaa.cse702051.medbook.service.TwoFactorService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/auth/2fa")
public class TwoFactorController {

    private final TwoFactorService twoFactorService;

    public TwoFactorController(TwoFactorService twoFactorService) {
        this.twoFactorService = twoFactorService;
    }

    private Long requireUserId(HttpServletRequest request) {
        JwtClaims claims = (JwtClaims) request.getAttribute(JwtAuthenticationFilter.CLAIMS_ATTRIBUTE);
        if (claims == null || claims.user().userId() == null) {
            throw new UnauthorizedException("YĂªu cáº§u chÆ°a Ä‘Æ°á»£c xĂ¡c thá»±c! Vui lĂ²ng Ä‘Äƒng nháº­p.");
        }
        return claims.user().userId();
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status(HttpServletRequest request) {
        return ResponseEntity.ok(twoFactorService.getStatus(requireUserId(request)));
    }

    @PostMapping("/setup")
    public ResponseEntity<Map<String, Object>> setup(HttpServletRequest request) {
        return ResponseEntity.ok(twoFactorService.setup(requireUserId(request)));
    }

    @PostMapping("/enable")
    public ResponseEntity<Map<String, Object>> enable(
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(twoFactorService.enable(requireUserId(request), body.get("code")));
    }

    @PostMapping("/disable")
    public ResponseEntity<Map<String, Object>> disable(
            HttpServletRequest request,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(twoFactorService.disable(requireUserId(request), body.get("code")));
    }
}
