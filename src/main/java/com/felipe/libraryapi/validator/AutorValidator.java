package com.felipe.libraryapi.validator;

import com.felipe.libraryapi.exceptions.RegistroDuplicadoException;
import com.felipe.libraryapi.model.Autor;
import com.felipe.libraryapi.repository.AutorRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AutorValidator {

    private final AutorRepository autorRepository;

    public AutorValidator(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    public void validaAutor(Autor autor) {
        if (existeAutor(autor)) {
            throw new RegistroDuplicadoException("Autor já existente");
        }
    }

    private boolean existeAutor(Autor autor) {
        Optional<Autor> autorEncontrado = autorRepository.findByNomeAndDataNascimentoAndNacionalidade(
                autor.getNome(),
                autor.getDataNascimento(),
                autor.getNacionalidade()
        );
        if (autor.getId() == null) {
            return autorEncontrado.isPresent();
        }
        return !autorEncontrado.get().equals(autorEncontrado.get().getId()) && autorEncontrado.isPresent();
    }
}
