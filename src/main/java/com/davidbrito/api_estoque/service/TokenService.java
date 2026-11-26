package com.davidbrito.api_estoque.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.davidbrito.api_estoque.entity.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TokenService {

    private static final String EMISSOR = "api-estoque";
    private final Algorithm algoritimo;

    public TokenService(@Value("${api.security.token.secret}") String segredo){
        this.algoritimo = Algorithm.HMAC256(segredo);
    }

    public String gerarToken(Usuario usuario){
        return JWT.create()
                .withIssuer(EMISSOR)
                .withSubject(usuario.getUsername())
                .withClaim("perfil", usuario.getPerfil().name())
                .withExpiresAt(Instant.now().plus(2, ChronoUnit.HOURS))
                .sign(algoritimo);
    }

    public String validarToken(String token){
        return JWT.require(algoritimo)
                .withIssuer(EMISSOR)
                .build()
                .verify(token)
                .getSubject();
    }
}
