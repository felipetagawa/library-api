package com.felipe.libraryapi.controller.mappers;

import com.felipe.libraryapi.DTO.AutorDTO;
import com.felipe.libraryapi.model.Autor;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AutorMapper {
    AutorDTO toAutorDTO(Autor autor);
    Autor toAutor(AutorDTO autorDTO);
}
