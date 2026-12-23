package com.englishplatform.auth.controller;

import com.englishplatform.auth.dto.AccountProfileDto;
import com.englishplatform.auth.dto.ChangePasswordRequest;
import com.englishplatform.auth.dto.DeleteAccountRequest;
import com.englishplatform.auth.dto.UpdateProfileRequest;
import com.englishplatform.auth.service.AccountService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/profile")
    public ResponseEntity<AccountProfileDto> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(accountService.getProfile(userDetails.getUsername()));
    }

    @PatchMapping("/profile")
    public ResponseEntity<AccountProfileDto> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(accountService.updateProfile(userDetails.getUsername(), request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        accountService.changePassword(userDetails.getUsername(), request);
        return ResponseEntity.ok(Map.of("message", "Senha atualizada com sucesso."));
    }

    @GetMapping(value = "/export", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> exportPersonalData(@AuthenticationPrincipal UserDetails userDetails) {
        Map<String, Object> payload = accountService.exportPersonalData(userDetails.getUsername());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"spec-lgpd-dados-pessoais.json\"")
                .body(payload);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody DeleteAccountRequest request,
            HttpServletResponse response
    ) {
        accountService.deleteAccount(userDetails.getUsername(), request, response);
        return ResponseEntity.noContent().build();
    }
}
