package com.davidbrito.api_estoque.config;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.davidbrito.api_estoque.repository.UsuarioRepository;
import com.davidbrito.api_estoque.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public SecurityFilter(TokenService tokenService, UsuarioRepository usuarioRepository){
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException{
        String token = recuperarToken(request);

        if (token != null){
            try{
                String login = tokenService.validarToken(token);
                usuarioRepository.findByLogin(login).ifPresent(usuario -> {
                    var autenticacao = new UsernamePasswordAuthenticationToken(
                            usuario, null, usuario.getAuthorities()
                    );
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                });
            } catch (JWTVerificationException e){
                // Token inválido ou expirado: a requisição segue sem usuário autenticado,
                // e as regras de acesso respondem com 401.
            }
        }

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request){
        String cabecalho= request.getHeader("Authorization");
        if(cabecalho != null && cabecalho.startsWith("Bearer ")){
            return cabecalho.substring(7);
        }
        return null;
    }
}
