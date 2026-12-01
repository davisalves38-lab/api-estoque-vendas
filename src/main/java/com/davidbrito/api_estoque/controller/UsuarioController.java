package com.davidbrito.api_estoque.controller;


import com.davidbrito.api_estoque.dto.UsuarioRequestDTO;
import com.davidbrito.api_estoque.dto.UsuarioResponseDTO;
import com.davidbrito.api_estoque.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dados){
        return ResponseEntity.status(201).body(service.criar(dados));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar(){
        return ResponseEntity.ok(service.listar());
    }
}
