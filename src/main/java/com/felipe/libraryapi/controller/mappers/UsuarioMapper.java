package com.felipe.libraryapi.controller.mappers;

import com.felipe.libraryapi.DTO.UsuarioDTO;
import com.felipe.libraryapi.model.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    UsuarioDTO toUsuarioDTO(Usuario usuario);
    Usuario toUsuario(UsuarioDTO usuarioDTO);
}
