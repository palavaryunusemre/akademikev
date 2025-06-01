package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.AuthService;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(AUTH)
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping(SIGN_IN)
    public ResponseEntity<?> signIn(@Valid @RequestBody SignInRequest signInRequest) {
        return ResponseEntity.ok(this.authService.signIn(signInRequest));
    }
    @PostMapping(value = LOG_IN)
    public ResponseEntity<?> logIn(@Valid @RequestBody LogInRequest logInRequest) {
        return ResponseEntity.ok(this.authService.logIn(logInRequest));
    }
    @PostMapping(value = LOG_OUT)
    public ResponseEntity<Result<String>> logOut(){
        return ResponseEntity.ok(this.authService.logOut());
    }
    @GetMapping(VALIDATE_TOKEN)
    public ResponseEntity<Result> validateToken(@RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(this.authService.validateToken(authorizationHeader));
    }
    @PostMapping(OAUTH2_GOOGLE)
    public ResponseEntity<DataResult<?>> oAuthGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        return ResponseEntity.ok(this.authService.processOAuthPostLogin(request.idToken));
    }
    @PostMapping(RESET_PASSWORD)
    public ResponseEntity<Result<String>> sendMail(@Valid @RequestBody EmailRequest request) {
        return ResponseEntity.ok(this.authService.passwordReset(request));
    }
    @PostMapping(NEW_PASSWORD)
    public ResponseEntity<Result<String>> newPassword(@Valid @RequestBody NewPasswordRequest request) {
        return ResponseEntity.ok(this.authService.newPassword(request));
    }
    @GetMapping(value = VERIFY_EMAIL, produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        String htmlContent = authService.verifyEmail(token);
        return ResponseEntity.ok()
                .header("X-Frame-Options", "DENY")
                .header("X-Content-Type-Options", "nosniff")
                .header("X-XSS-Protection", "0")
                .header("Cache-Control", "no-cache, no-store, max-age=0, must-revalidate")
                .header("Pragma", "no-cache")
                .header("Expires", "0")
                .contentType(MediaType.TEXT_HTML)
                .body(htmlContent);
    }
    @PostMapping(UPDATE_PASSWORD)
    public ResponseEntity<Result<String>> updatePassword(@Valid @RequestBody UpdatePasswordRequest request) {
        return ResponseEntity.ok(authService.updatePassword(request));
    }
    @PostMapping(TEACHER_RECOURSE)
    public ResponseEntity<Result<String>> teacherRecourse(@Valid @RequestBody TeacherRecourseRequest request) {
        return ResponseEntity.ok(this.authService.teacherRecourse(request));
    }
}
