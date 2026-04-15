package com.inventory.flashsale.user.service;

import com.inventory.flashsale.common.exception.BusinessException;
import com.inventory.flashsale.config.SecurityJwtProperties;
import com.inventory.flashsale.user.dto.AuthTokenResponse;
import com.inventory.flashsale.user.dto.CurrentUserResponse;
import com.inventory.flashsale.user.dto.LoginRequest;
import com.inventory.flashsale.user.dto.RegisterRequest;
import com.inventory.flashsale.user.dto.UserRegistrationResponse;
import com.inventory.flashsale.user.entity.UserAccount;
import com.inventory.flashsale.user.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class AuthService {

    private static final List<String> DEFAULT_AUTHORITIES = List.of("ROLE_USER");

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final SecurityJwtProperties securityJwtProperties;

    public AuthService(
        UserAccountRepository userAccountRepository,
        PasswordEncoder passwordEncoder,
        JwtEncoder jwtEncoder,
        SecurityJwtProperties securityJwtProperties
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.securityJwtProperties = securityJwtProperties;
    }

    @Transactional
    public UserRegistrationResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userAccountRepository.existsByUsername(username)) {
            throw new BusinessException("USER_ALREADY_EXISTS", "用户名已存在");
        }

        UserAccount userAccount = new UserAccount();
        userAccount.setUsername(username);
        userAccount.setPassword(passwordEncoder.encode(request.password()));
        userAccount.setCreatedTime(LocalDateTime.now());

        UserAccount savedUser = userAccountRepository.save(userAccount);
        return new UserRegistrationResponse(savedUser.getId(), savedUser.getUsername(), savedUser.getCreatedTime());
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse login(LoginRequest request) {
        UserAccount userAccount = userAccountRepository.findByUsername(request.username().trim())
            .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS", "用户名或密码错误"));

        if (!passwordEncoder.matches(request.password(), userAccount.getPassword())) {
            throw new BusinessException("INVALID_CREDENTIALS", "用户名或密码错误");
        }

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(securityJwtProperties.getExpiration());

        JwtClaimsSet claimsSet = JwtClaimsSet.builder()
            .issuer(securityJwtProperties.getIssuer())
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .subject(userAccount.getUsername())
            .claim("uid", userAccount.getId())
            .claim("authorities", DEFAULT_AUTHORITIES)
            .build();

        String token = jwtEncoder.encode(
            JwtEncoderParameters.from(
                JwsHeader.with(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build(),
                claimsSet
            )
        ).getTokenValue();

        return new AuthTokenResponse(userAccount.getId(), userAccount.getUsername(), token, expiresAt);
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUser(Long userId) {
        UserAccount userAccount = userAccountRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        return new CurrentUserResponse(userAccount.getId(), userAccount.getUsername(), userAccount.getCreatedTime());
    }

    public Long extractUserId(Object userIdClaim) {
        if (userIdClaim instanceof Number number) {
            return number.longValue();
        }
        if (userIdClaim instanceof String stringValue) {
            return Long.parseLong(stringValue);
        }
        throw new BusinessException("INVALID_TOKEN", "无效的用户身份");
    }
}
