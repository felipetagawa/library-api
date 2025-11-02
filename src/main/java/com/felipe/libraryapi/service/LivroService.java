package com.felipe.libraryapi.service;

import com.felipe.libraryapi.DTO.ResultadoConsultaLivroDTO;
import com.felipe.libraryapi.model.GeneroLivro;
import com.felipe.libraryapi.model.Livro;
import com.felipe.libraryapi.model.Usuario;
import com.felipe.libraryapi.repository.LivroRepository;
import com.felipe.libraryapi.repository.specs.LivroSpecs;
import com.felipe.libraryapi.security.SecurityService;
import com.felipe.libraryapi.validator.LivroValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final LivroValidator livroValidator;
    private final SecurityService securityService;

    public LivroService(LivroRepository livroRepository, LivroValidator livroValidator, SecurityService securityService) {
        this.livroRepository = livroRepository;
        this.livroValidator = livroValidator;
        this.securityService = securityService;
    }


    public Livro salvar(Livro livro) {
        livroValidator.validar(livro);
        Usuario usuario = securityService.obterUsuarioLogado();
        livro.setUsuario(usuario);
        return livroRepository.save(livro);
    }

    public Optional<Livro> obterDetalhes(UUID id) {
        return livroRepository.findById(id);
    }

    public void deletar(Livro livro) {
        livroRepository.delete(livro);
    }

    public Page<Livro> pesquisa(
            String isbn,
            String titulo,
            String nomeAutor,
            GeneroLivro genero,
            Integer anoPublicacao,
            Integer pagina,
            Integer tamanhoPagina
    ) {
        Specification<Livro> specs = Specification.where((root, query, cb) -> cb.conjunction());

        if (isbn != null) {
            specs = specs.and(LivroSpecs.isbnEqual(isbn));
        }

        if (titulo != null) {
            specs = specs.and(LivroSpecs.tituloLike(titulo));
        }

        if (genero != null) {
            specs = specs.and(LivroSpecs.generoEqual(genero));
        }

        if (anoPublicacao != null) {
            specs = specs.and(LivroSpecs.anoPublicacaoEqual(anoPublicacao));
        }

        if (nomeAutor != null) {
            specs = specs.and(LivroSpecs.nomeAutorLike(nomeAutor));
        }

        Pageable pageRequest = PageRequest.of(pagina, tamanhoPagina);
        return livroRepository.findAll(specs, pageRequest);
    }

    public Livro atualizar(Livro livro) {
        if (livro.getId() == null) {
            throw new IllegalArgumentException("Não é possível atualizar um livro inexistente");
        }
        livroValidator.validar(livro);
        return livroRepository.save(livro);
    }
}
