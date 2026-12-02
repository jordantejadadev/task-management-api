package com.task.taskApp.service;

import com.task.taskApp.dto.LoginRequestDTO;
import com.task.taskApp.dto.LoginResponseDTO;
import com.task.taskApp.dto.RefreshTokenRequestDTO;
import com.task.taskApp.entity.RefreshToken;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public LoginResponseDTO login(LoginRequestDTO request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

//        String token = jwtService.generateToken(request.getUsername());
//        return new LoginResponseDTO(token);


        String accessToken = jwtService.generateAccessToken(request.getUsername());
        String refreshToken = jwtService.generateRefreshToken(request.getUsername());

        refreshTokenService.save(request.getUsername(), refreshToken);

        return new LoginResponseDTO(accessToken, refreshToken);
    }

//    public String refreshAccessToken(RefreshTokenRequestDTO request) {
//
//        String refreshToken = request.getRefreshToken();
//
//        try {
//
//            String type = jwtService.extractType(refreshToken);
//
//            if (!"refresh".equals(type)) {
//                throw new IllegalArgumentException("Token incorrecto");
//            }
//
//            String username = jwtService.extractUsername(refreshToken);
//
//            return jwtService.generateAccessToken(username);
//
//        } catch (JwtException | IllegalArgumentException ex) {
//            throw new ResponseStatusException(
//                    HttpStatus.UNAUTHORIZED,
//                    "Refresh token inválido o expirado"
//            );
//        }
//    }

    public LoginResponseDTO refreshAccessToken(RefreshTokenRequestDTO request) {

        String oldRefreshToken = request.getRefreshToken();

        try {

            RefreshToken storedToken = refreshTokenService.validate(oldRefreshToken);

            String username = jwtService.extractUsername(oldRefreshToken);

            refreshTokenService.revoke(storedToken);

            String newAccessToken = jwtService.generateAccessToken(username);
            String newRefreshToken = jwtService.generateRefreshToken(username);

            refreshTokenService.save(username, newRefreshToken);

            return new LoginResponseDTO(newAccessToken, newRefreshToken);

        } catch (JwtException | IllegalArgumentException ex) {

//            ex.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token inválido o expirado"
            );
        }
    }

    public void logout(RefreshTokenRequestDTO request) {
        RefreshToken storedToken = refreshTokenService.validate(request.getRefreshToken());
        refreshTokenService.revoke(storedToken);
    }
}