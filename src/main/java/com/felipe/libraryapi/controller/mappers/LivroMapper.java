package com.felipe.libraryapi.controller.mappers;

import com.felipe.libraryapi.DTO.AutorDTO;
import com.felipe.libraryapi.DTO.CadastroLivroDTO;
import com.felipe.libraryapi.DTO.ResultadoConsultaLivroDTO;
import com.felipe.libraryapi.model.Livro;
import com.felipe.libraryapi.repository.AutorRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring", uses =  {AutorMapper.class})
public abstract class LivroMapper {

    @Autowired
    AutorRepository autorRepository;

    @Mapping(target = "autor", expression = "java( autorRepository.findById(dto.idAutor()).orElse(null))")
    public abstract Livro toLivro(CadastroLivroDTO dto);

    public abstract ResultadoConsultaLivroDTO toDTO(Livro livro);
}
