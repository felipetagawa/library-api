package com.felipe.libraryapi.service;

import com.felipe.libraryapi.exceptions.AutorPossuiLivrosException;
import com.felipe.libraryapi.model.Autor;
import com.felipe.libraryapi.model.Usuario;
import com.felipe.libraryapi.repository.AutorRepository;
import com.felipe.libraryapi.repository.LivroRepository;
import com.felipe.libraryapi.security.SecurityService;
import com.felipe.libraryapi.validator.AutorValidator;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AutorService {

    private final AutorRepository autorRepository;
    private final AutorValidator autorValidator;
    private final LivroRepository livroRepository;
    private final SecurityService securityService;

    public AutorService(AutorRepository autorRepository, AutorValidator autorValidator, LivroRepository livroRepository, SecurityService securityService) {
        this.autorRepository = autorRepository;
        this.autorValidator = autorValidator;
        this.livroRepository = livroRepository;
        this.securityService = securityService;
    }

    public List<Autor> pesquisar(String nome, String nacionalidade) {
        if (nome != null && nacionalidade != null) {
            return autorRepository.findByNomeAndNacionalidade(nome, nacionalidade);
        }

        if (nome != null) {
            return autorRepository.findByNome(nome);
        }

        if (nacionalidade != null) {
            return autorRepository.findByNacionalidade(nacionalidade);
        }

        return autorRepository.findAll();
    }

    public List<Autor> pesquisaByExample(String nome, String nacionalidade) {
        var autor = new Autor();
        autor.setNome(nome);
        autor.setNacionalidade(nacionalidade);
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnorePaths("id", "dataNascimento", "dataCadastro")
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);
        Example<Autor> example = Example.of(autor, matcher);
        return autorRepository.findAll(example);
    }

    public Autor salvar(Autor autor) {
        autorValidator.validaAutor(autor);
        Usuario usuario = securityService.obterUsuarioLogado();
        autor.setUsuario(usuario);
        return autorRepository.save(autor);
    }

    public Optional<Autor> buscarPorId(UUID id) {
        return autorRepository.findById(id);
    }

    public void deletar(Autor autor) {
        if (possuiLivro(autor)) {
            throw new AutorPossuiLivrosException("Autor que possui livros não pode ser deletado");
        }
        autorRepository.delete(autor);
    }

    public void atualizar(Autor autor) {
        if (autor.getId() == null) {
            throw new IllegalArgumentException("só é possivel atualizar um Autor existente");
        }
        autorValidator.validaAutor(autor);
        autorRepository.save(autor);
    }

    private boolean possuiLivro(Autor autor) {
        if (livroRepository.existsByAutorId(autor.getId())) {
            return true;
        }
        return false;
    }
}
