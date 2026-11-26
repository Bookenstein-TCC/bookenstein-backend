package com.bookenstein.backend.service;

import com.bookenstein.backend.dto.DadosLivroRequest;
import com.bookenstein.backend.dto.LivroResponse;
import com.bookenstein.backend.dto.PaginaLivrosResponse;
import com.bookenstein.backend.model.Livro;
import com.bookenstein.backend.repository.LivroRepository;
import com.bookenstein.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final MongoOperations mongoOperations;

    public LivroResponse cadastrar(String proprietarioId, DadosLivroRequest request) {
        validarProprietario(proprietarioId);

        Livro livro = new Livro();
        livro.setProprietarioId(proprietarioId);
        livro.setTitulo(request.titulo().strip());
        livro.setAutor(request.autor().strip());
        livro.setFormato(request.formato());
        livro.setPosse(request.posse());
        livro.setStatusLeitura(request.statusLeitura());
        livro.setFavorito(Boolean.TRUE.equals(request.favorito()));

        return paraResponse(livroRepository.save(livro));
    }

    public PaginaLivrosResponse listar(String proprietarioId, int pagina, int tamanho, String busca) {
        validarProprietario(proprietarioId);
        PageRequest paginacao = PageRequest.of(pagina, tamanho, Sort.by("id"));
        Page<Livro> livros;
        if (busca == null || busca.isBlank()) {
            livros = livroRepository.findByProprietarioId(proprietarioId, paginacao);
        } else {
            Pattern termo = Pattern.compile(
                    Pattern.quote(busca.strip()), Pattern.CASE_INSENSITIVE);
            livros = livroRepository.buscarPorTituloOuAutor(proprietarioId, termo, paginacao);
        }
        Page<LivroResponse> resultado = livros.map(this::paraResponse);

        return new PaginaLivrosResponse(
                resultado.getContent(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages()
        );
    }

    public LivroResponse consultar(String proprietarioId, String livroId) {
        validarProprietario(proprietarioId);
        return livroRepository.findByIdAndProprietarioId(livroId, proprietarioId)
                .map(this::paraResponse)
                .orElseThrow(this::livroNaoEncontrado);
    }

    public LivroResponse atualizar(String proprietarioId, String livroId, DadosLivroRequest request) {
        validarProprietario(proprietarioId);

        Query consulta = Query.query(Criteria.where("id").is(livroId)
                .and("proprietarioId").is(proprietarioId));
        Update alteracoes = new Update()
                .set("titulo", request.titulo().strip())
                .set("autor", request.autor().strip())
                .set("formato", request.formato())
                .set("posse", request.posse())
                .set("statusLeitura", request.statusLeitura())
                .set("favorito", Boolean.TRUE.equals(request.favorito()));

        Livro atualizado = mongoOperations.findAndModify(
                consulta, alteracoes, FindAndModifyOptions.options().returnNew(true), Livro.class);
        if (atualizado == null) {
            throw livroNaoEncontrado();
        }

        return paraResponse(atualizado);
    }

    public void excluir(String proprietarioId, String livroId) {
        validarProprietario(proprietarioId);
        if (livroRepository.deleteByIdAndProprietarioId(livroId, proprietarioId) == 0) {
            throw livroNaoEncontrado();
        }
    }

    private ResponseStatusException livroNaoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado");
    }

    private void validarProprietario(String proprietarioId) {
        if (proprietarioId == null || proprietarioId.isBlank()
                || !usuarioRepository.existsById(proprietarioId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }

    private LivroResponse paraResponse(Livro livro) {
        return new LivroResponse(
                livro.getId(),
                livro.getProprietarioId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getFormato(),
                livro.getPosse(),
                livro.getStatusLeitura(),
                livro.isFavorito()
        );
    }
}
