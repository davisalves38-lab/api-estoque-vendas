package com.davidbrito.api_estoque.config;

import com.davidbrito.api_estoque.entity.Perfil;
import com.davidbrito.api_estoque.entity.Usuario;
import com.davidbrito.api_estoque.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String senhaAdmin;

    public DadosIniciais(UsuarioRepository usuarioRepository,
                         PasswordEncoder passwordEncoder,
                         @Value("${app.admin.senha}") String senhaAdmin){
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.senhaAdmin = senhaAdmin;
    }

    @Override
    public void run(String... args){
        if (!usuarioRepository.existsByLogin("admin")){
            Usuario admin = new Usuario("admin", passwordEncoder.encode(senhaAdmin), Perfil.ADMIN);
            usuarioRepository.save(admin);
        }

    }

}
