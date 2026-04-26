package com.rentFlow.Manager.service;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import com.rentFlow.Manager.dto.request.LoginRequest;
import com.rentFlow.Manager.dto.request.RegisterRequest;
import com.rentFlow.Manager.dto.response.AuthResponse;
import com.rentFlow.Manager.entity.Profile;
import com.rentFlow.Manager.repository.ProfileRepository;
import com.rentFlow.Manager.security.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final ProfileRepository profileRepository;
    private final JwtService jwtService;

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.anon-key}")
    private String anonKey;

    private final WebClient webClient = WebClient.create();

    /**
     * Register: create Supabase Auth user → profile row auto-created by DB trigger.
     * We then patch the profile with company/phone from the request.
     */
    @Transactional
    public AuthResponse register(RegisterRequest req) {

        Map<String, Object> supabaseResponse = callSupabaseSignUp(req);

        log.info("Supabase Response: {}", supabaseResponse);

        // ✅ For /signup, the root response IS the user object
        // Validate by checking "id" key directly
        Object idObj = supabaseResponse.get("id");

        if (idObj == null) {
            String errorMsg = (String) supabaseResponse.getOrDefault(
                "msg", "Registration failed in Supabase");
            throw new RuntimeException(errorMsg);
        }

        // ✅ Extract userId directly from root, not from supabaseResponse.get("user")
        UUID userId = UUID.fromString(idObj.toString());

        Profile profile = profileRepository.findByUserId(userId)
            .orElseGet(() -> {
                Profile p = Profile.builder()
                    .userId(userId)
                    .fullName(req.getFullName())
                    .build();
                return profileRepository.save(p);
            });

        profile.setFullName(req.getFullName());
        profile.setCompanyName(req.getCompanyName());
        profile.setPhone(req.getPhone());

        profileRepository.save(profile);

        String token = jwtService.generateToken(
            userId,
            profile.getId(),
            req.getEmail()
        );

        return AuthResponse.builder()
            .accessToken(token)
            .profileId(profile.getId())
            .fullName(profile.getFullName())
            .email(req.getEmail())
            .build();
    }

    public AuthResponse login(LoginRequest req) {
        // 1. Validate with Supabase Auth
        Map<String, Object> supabaseResponse = callSupabaseSignIn(req);

        UUID userId = UUID.fromString((String) ((Map<?, ?>) supabaseResponse.get("user")).get("id"));

        // 2. Load profile
        Profile profile = profileRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Profile not found for user: " + userId));

        // 3. Issue JWT
        String token = jwtService.generateToken(userId, profile.getId(), req.getEmail());

        return AuthResponse.builder()
            .accessToken(token)
            .profileId(profile.getId())
            .fullName(profile.getFullName())
            .email(req.getEmail())
            .build();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callSupabaseSignUp(RegisterRequest req) {
        return webClient.post()
            .uri(supabaseUrl + "/auth/v1/signup")
            .header("apikey", anonKey)
            .header("Authorization", "Bearer " + anonKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(Mono.just(Map.of(
                "email", req.getEmail(),
                "password", req.getPassword(),
                "data", Map.of("full_name", req.getFullName())
            )), Map.class)
            .retrieve()
            // ADD THIS BLOCK ↓
            .onStatus(status -> status.value() == 429, clientResponse ->
                Mono.error(new IllegalArgumentException(
                    "Too many registration attempts. Please try again later.")))
            .onStatus(status -> status.value() == 422, clientResponse ->
                Mono.error(new IllegalArgumentException(
                    "Email already registered.")))
            .onStatus(status -> status.is4xxClientError(), clientResponse ->
                clientResponse.bodyToMono(Map.class)
                    .map(body -> body.getOrDefault("msg", "Registration failed").toString())
                    .flatMap(msg -> Mono.error(new IllegalArgumentException(msg))))
            // ADD THIS BLOCK ↑
            .bodyToMono(Map.class)
            .block();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callSupabaseSignIn(LoginRequest req) {
        return webClient.post()
            .uri(supabaseUrl + "/auth/v1/token?grant_type=password")
            .header("apikey", anonKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(Mono.just(Map.of(
                "email", req.getEmail(),
                "password", req.getPassword()
            )), Map.class)
            .retrieve()
            .bodyToMono(Map.class)
            .block();
    }
}