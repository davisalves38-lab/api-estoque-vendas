package com.davidbrito.api_estoque.dto;

import com.davidbrito.api_estoque.entity.Perfil;
import com.davidbrito.api_estoque.entity.Usuario;

public record UsuarioResponseDTO(Long id, String login, Perfil perfil) {
    public UsuarioResponseDTO(Usuario usuario){
        this(usuario.getId(), usuario.getUsername(), usuario.getPerfil());
    }
}
