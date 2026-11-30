package contabilidade.saas.demo.auth.controller;

import contabilidade.saas.demo.auth.dto.ApiMessage;
import contabilidade.saas.demo.auth.dto.ApiResponse;
import contabilidade.saas.demo.auth.dto.AuthResponse;
import contabilidade.saas.demo.auth.dto.LoginRequest;
import contabilidade.saas.demo.auth.dto.RegisterRequest;
import contabilidade.saas.demo.auth.service.AuthService;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Duration TOKEN_MAX_AGE = Duration.ofDays(7);
    private final AuthService authService;
    private final boolean secureCookie;

    public AuthController(AuthService authService, @Value("${app.auth.cookie.secure}") boolean secureCookie) {
        this.authService = authService;
        this.secureCookie = secureCookie;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, tokenCookie(response.token()).toString())
                .body(new ApiResponse(response.user(), "Usuário cadastrado com sucesso"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiMessage> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, tokenCookie(response.token()).toString())
                .body(new ApiMessage("Login realizado com sucesso"));
    }

    @GetMapping("/csrf")
    public ApiMessage csrf(CsrfToken csrfToken) {
        return new ApiMessage("CSRF token issued");
    }

    private ResponseCookie tokenCookie(String token) {
        return ResponseCookie.from("token", token)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path("/")
                .maxAge(TOKEN_MAX_AGE)
                .build();
    }
}
