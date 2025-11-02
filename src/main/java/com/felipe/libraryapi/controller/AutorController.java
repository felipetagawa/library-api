package com.felipe.libraryapi.controller;

import com.felipe.libraryapi.DTO.AutorDTO;
import com.felipe.libraryapi.DTO.ErroResposta;
import com.felipe.libraryapi.controller.mappers.AutorMapper;
import com.felipe.libraryapi.exceptions.AutorPossuiLivrosException;
import com.felipe.libraryapi.exceptions.RegistroDuplicadoException;
import com.felipe.libraryapi.model.Autor;
import com.felipe.libraryapi.security.SecurityService;
import com.felipe.libraryapi.service.AutorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("autores")
public class AutorController implements GenericController {

    private final AutorService autorService;
    private final AutorMapper mapper;

    public AutorController(AutorService autorService, AutorMapper mapper) {
        this.autorService = autorService;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('GERENTE')")
    public ResponseEntity<?> salvar(@RequestBody @Valid AutorDTO autorDTO) {
        Autor autorEntidade = mapper.toAutor(autorDTO);
        autorService.salvar(autorEntidade);
        URI location = gerarHeaderLocation(autorDTO.id());
        return ResponseEntity.created(location).build();

    }

    @GetMapping("{id}")
    @PreAuthorize("hasAnyRole('OPERADOR', 'GERENTE')")
    public ResponseEntity<?> obterDetalhes(@PathVariable String id) {
        var idAutor = UUID.fromString(id);
        Optional<Autor> autorOptional = autorService.buscarPorId(idAutor);
        return autorService
                .buscarPorId(idAutor)
                .map(autor -> {
                    AutorDTO autorDTO = mapper.toAutorDTO(autor);
                    return ResponseEntity.ok(autorDTO);
                }).orElseGet(() -> ResponseEntity.notFound().build());

    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('GERENTE')")
    public ResponseEntity<Void> deletar(@PathVariable String id) {
        var idAutor = UUID.fromString(id);
        Optional<Autor> autorOptional = autorService.buscarPorId(idAutor);
        if (autorOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        autorService.deletar(autorOptional.get());
        return ResponseEntity.noContent().build();

    }

    @GetMapping
    public ResponseEntity<List<AutorDTO>> pesquisar(@RequestParam(value = "nome", required = false) String nome,
                                                    @RequestParam(value = "nacionalidade", required = false) String nacionalidade) {
        List<Autor> resultado = autorService.pesquisaByExample(nome, nacionalidade);
        List<AutorDTO> lista = resultado.stream().map(
                mapper::toAutorDTO
        ).collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    @PreAuthorize("hasRole('GERENTE')")
    public ResponseEntity<Void> atualizar(@Valid @PathVariable String id, @RequestBody AutorDTO autorDTO) {
        var idAutor = UUID.fromString(id);
        Optional<Autor> autorOptional = autorService.buscarPorId(idAutor);
        if (autorOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Autor autor = autorOptional.get();
        autor.setNome(autorDTO.nome());
        autor.setDataNascimento(autorDTO.dataNascimento());
        autor.setNacionalidade(autorDTO.nacionalidade());
        autorService.atualizar(autor);

        return ResponseEntity.noContent().build();
    }

}
