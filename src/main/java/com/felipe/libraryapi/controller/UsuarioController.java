package com.felipe.libraryapi.controller;

import com.felipe.libraryapi.DTO.UsuarioDTO;
import com.felipe.libraryapi.controller.mappers.UsuarioMapper;
import com.felipe.libraryapi.model.Usuario;
import com.felipe.libraryapi.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    public UsuarioController(UsuarioService usuarioService, UsuarioMapper usuarioMapper) {
        this.usuarioService = usuarioService;
        this.usuarioMapper = usuarioMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Void> salvar(@RequestBody @Valid UsuarioDTO dto){
        var usuario = usuarioMapper.toUsuario(dto);
        usuarioService.salvar(usuario);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<UsuarioDTO>> listar(){
        List<Usuario> usuarios = usuarioService.listar();
        List<UsuarioDTO> usuarioDTO = usuarios.stream()
                .map(usuarioMapper::toUsuarioDTO)
                .toList();
        return ResponseEntity.ok(usuarioDTO);
    }
}
