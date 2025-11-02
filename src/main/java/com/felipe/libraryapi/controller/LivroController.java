package com.felipe.libraryapi.controller;

import com.felipe.libraryapi.DTO.CadastroLivroDTO;
import com.felipe.libraryapi.DTO.ErroResposta;
import com.felipe.libraryapi.DTO.ResultadoConsultaLivroDTO;
import com.felipe.libraryapi.controller.mappers.LivroMapper;
import com.felipe.libraryapi.exceptions.CampoInvalidoException;
import com.felipe.libraryapi.exceptions.RegistroDuplicadoException;
import com.felipe.libraryapi.model.GeneroLivro;
import com.felipe.libraryapi.model.Livro;
import com.felipe.libraryapi.service.LivroService;
import com.felipe.libraryapi.validator.LivroValidator;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("livros")
public class LivroController implements GenericController {

    private final LivroService livroService;

    private final LivroMapper livroMapper;

    public LivroController(LivroService livroService, LivroMapper livroMapper) {
        this.livroService = livroService;
        this.livroMapper = livroMapper;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OPERADOR', 'GERENTE')")
    public ResponseEntity<Void> cadastrarLivro(@RequestBody @Valid CadastroLivroDTO livroDTO) {

        Livro livro = livroMapper.toLivro(livroDTO);
        livroService.salvar(livro);
        var url = gerarHeaderLocation(livro.getId());
        return ResponseEntity.created(url).build();

    }

    @GetMapping("{id}")
    public ResponseEntity<ResultadoConsultaLivroDTO> obterDetalhes(@PathVariable String id) {
        return livroService.obterDetalhes(UUID.fromString(id))
                .map(livro -> {
                    var dto = livroMapper.toDTO(livro);
                    return ResponseEntity.ok(dto);
                }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("{id}")
    public ResponseEntity<?> deletar(@PathVariable String id) {
        return livroService.obterDetalhes(UUID.fromString(id))
                .map(livro -> {
                    livroService.deletar(livro);
                    return ResponseEntity.noContent().build();
                }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<ResultadoConsultaLivroDTO>> pesquisar(
            @RequestParam(value = "isbn", required = false) String isbn,
            @RequestParam(value = "titulo", required = false) String titulo,
            @RequestParam(value = "nome-autor", required = false) String nomeAutor,
            @RequestParam(value = "genero", required = false) GeneroLivro genero,
            @RequestParam(value = "ano-publicacao", required = false) Integer anoPublicacao,
            @RequestParam(value = "pagina", defaultValue = "0") Integer pagina,
            @RequestParam(value = "tamanho-pagina", defaultValue = "10") Integer tamanhoPagina
            ) {
       Page<Livro> paginaResultado = livroService.pesquisa(isbn, titulo, nomeAutor, genero, anoPublicacao,  pagina, tamanhoPagina);

       Page<ResultadoConsultaLivroDTO> resultado = paginaResultado.map(livroMapper::toDTO);

       return ResponseEntity.ok(resultado);
    }

    @PutMapping("{id}")
    public ResponseEntity<?> atualizar(@PathVariable String id, @RequestBody @Valid CadastroLivroDTO dto) {
        return livroService.obterDetalhes(UUID.fromString(id))
                .map(livro ->  {
                    Livro entidadeAux = livroMapper.toLivro(dto);

                    livro.setDataPublicacao(entidadeAux.getDataPublicacao());
                    livro.setIsbn(entidadeAux.getIsbn());
                    livro.setPreco(entidadeAux.getPreco());
                    livro.setGenero(entidadeAux.getGenero());
                    livro.setTitulo(entidadeAux.getTitulo());
                    livro.setAutor(entidadeAux.getAutor());

                    livroService.atualizar(livro);

                    return ResponseEntity.noContent().build();

                }).orElseGet( () -> ResponseEntity.notFound().build() );

    }

    @GetMapping("/teste")
    public void teste() {
        throw new CampoInvalidoException("preco", "Preço obrigatório a partir de livros 2020");
    }

}
