package com.davidbrito.api_estoque.service;

import com.davidbrito.api_estoque.dto.UsuarioRequestDTO;
import com.davidbrito.api_estoque.dto.UsuarioResponseDTO;
import com.davidbrito.api_estoque.entity.Usuario;
import com.davidbrito.api_estoque.exception.RegraNegocioException;
import com.davidbrito.api_estoque.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder){
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponseDTO criar(UsuarioRequestDTO dados){
        String login = dados.login().trim().toLowerCase();
        if (repository.existsByLogin(login)){
            throw new RegraNegocioException("Já existe um usuário com o login " + login);
        }
        Usuario usuario = new Usuario(login, passwordEncoder.encode(dados.senha()), dados.perfil());
        return new UsuarioResponseDTO(repository.save(usuario));
    }

    public List<UsuarioResponseDTO> listar(){
        return repository.findAll()
                .stream()
                .map(UsuarioResponseDTO::new)
                .toList();
    }
}
