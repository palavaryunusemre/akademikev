package com.eva.akademikev.config;

import com.eva.akademikev.business.concretes.AuthManager;
import com.eva.akademikev.services.concretes.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import static com.eva.akademikev.config.RestApis.*;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CallbackAuthenticationFilter callbackAuthenticationFilter;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final AuthManager authManager;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .cors(Customizer.withDefaults())
                .authorizeRequests(authorizeRequests -> authorizeRequests
                        .requestMatchers(
                                AUTH + SIGN_IN,
                                AUTH + LOG_IN,
                                AUTH + OAUTH2_GOOGLE,
                                AUTH + RESET_PASSWORD,
                                AUTH + NEW_PASSWORD,
                                AUTH + VERIFY_EMAIL,
                                MEETING + END_MEETING + "**",
                                MEETING + LEAVE_MEETING + "**",
                                CONTRACT + GET_CONTRACT + "**",
                                PAYMENT + PAYMENT_CALLBACK + "**",
                                TEACHER + GET_TEACHERS,
                                AUTH + TEACHER_RECOURSE,
                                EDUCATION_PACKAGE+GET_EDUCATION_PACKAGE,
                                "images/**",
                                "/actuator/prometheus",
                                "/actuator/health"
                        ).permitAll()
                        //.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(ADMIN + "**", TEACHER + GET_PASSIVE_TEACHER,
                                TEST + MOCK_EXAM_STATUS,
                                TEST + MOCK_EXAM_NEW_SUBSCRIPTION,
                                TEST + MOCK_EXAM_UPDATE,
                                EDUCATION_PACKAGE+CREATE_EDUCATION_PACKAGE,
                                EDUCATION_PACKAGE+UPDATE_EDUCATION_PACKAGE,
                                EDUCATION_PACKAGE+CREATE_ADD_EDUCATION_PACKAGE_LESSONS,
                                EDUCATION_PACKAGE+UPDATE_EDUCATION_PACKAGE,
                                EDUCATION_PACKAGE+DELETE_EDUCATION_PACKAGE_LESSONS,
                                EDUCATION_PACKAGE+CREATE_CLASS,
                                EDUCATION_PACKAGE+UPDATE_EDUCATION_PACKAGE_CLASSES,
                                EDUCATION_PACKAGE+UPDATE_EDUCATION_PACKAGE_CLASSES_TIME,
                                EDUCATION_PACKAGE+ASSIGN_LESSON_TEACHER,
                                EDUCATION_PACKAGE+ASSIGN_CLASS_STUDENT,
                                COUPON+CREATE_COUPON,
                                COUPON+CREATE_TEACHER_COUPON,
                                TEACHER+SET_COUPON_KEY
                        ).hasAnyAuthority("ADMIN")
                        .requestMatchers(TEACHER + TEACHER_ACCOUNT_VISIBLE_UPDATE,
                                TEACHER + GET_TEACHER_WEEKLY_CLASS,
                                TEACHER + CREATE_CLASS,
                                TEACHER + UPDATE_CV,
                                TEACHER + CREATE_CV
                        ).hasAnyAuthority("TEACHER")
                        .requestMatchers(MEETING + CREATE_MEETING, MEETING + TEACHER_REJOIN_MEETING).hasAnyAuthority("ADMIN", "TEACHER")
                        .anyRequest().authenticated())
                .oauth2Login(oauth2 -> oauth2.disable())
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .accessDeniedPage("/index.html"))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .headers(headers -> headers
                        .frameOptions(frame -> frame.disable())
                        .xssProtection(xss -> xss.disable())
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src * 'unsafe-inline' 'unsafe-eval'; " +
                                        "script-src * 'unsafe-inline' 'unsafe-eval'; " +
                                        "style-src * 'unsafe-inline';")
                        )
                )
                .authenticationProvider(authenticationProvider)
                .addFilterAt(callbackAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAt(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(MEETING + END_MEETING + "**", MEETING + LEAVE_MEETING + "**", AUTH + VERIFY_EMAIL, PAYMENT + PAYMENT_CALLBACK + "**")
                        .disable()
                );
        return httpSecurity.build();
    }
}