package com.davidbrito.api_estoque.controller;

import com.davidbrito.api_estoque.dto.LoginRequestDTO;
import com.davidbrito.api_estoque.dto.TokenResponseDTO;
import com.davidbrito.api_estoque.entity.Usuario;
import com.davidbrito.api_estoque.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AutenticacaoController(AuthenticationManager authenticationManager, TokenService tokenService){
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dados){
        var credenciais = new UsernamePasswordAuthenticationToken(dados.login(), dados.senha());
        Authentication autenticacao = authenticationManager.authenticate(credenciais);

        Usuario usuario = (Usuario) autenticacao.getPrincipal();
        String token = tokenService.gerarToken(usuario);

        return ResponseEntity.ok(new TokenResponseDTO(token, "Bearer"));
    }
}
