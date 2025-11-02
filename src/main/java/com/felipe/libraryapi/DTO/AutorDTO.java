package com.felipe.libraryapi.DTO;

import com.felipe.libraryapi.model.Autor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record AutorDTO(UUID id,
                       @NotBlank(message = "campo obrigatório")
                       @Size(min = 2, max = 100, message = "Tamanho fora do padrão")
                       String nome,
                       @NotNull(message = "campo obrigatório")
                       @Past(message = "nao pode ser data futura")
                       LocalDate dataNascimento,
                       @NotBlank(message = "campo obrigatório")
                       @Size(min = 2, max = 100, message = "Tamanho fora do padrão")
                       String nacionalidade) {

    public Autor mapearParaAutor(){
        Autor autor = new Autor();
        autor.setNome(this.nome);
        autor.setDataNascimento(this.dataNascimento);
        autor.setNacionalidade(this.nacionalidade);
        return autor;
    }
}

