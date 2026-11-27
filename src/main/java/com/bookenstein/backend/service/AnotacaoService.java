package com.bookenstein.backend.service;

import com.bookenstein.backend.dto.AnotacaoResponse;
import com.bookenstein.backend.dto.DadosAnotacaoRequest;
import com.bookenstein.backend.model.Anotacao;
import com.bookenstein.backend.model.Livro;
import com.bookenstein.backend.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnotacaoService {

    private final LivroService livroService;
    private final LivroRepository livroRepository;
    private final MongoOperations mongoOperations;

    public AnotacaoResponse cadastrar(String proprietarioId, String livroId, DadosAnotacaoRequest request) {
        Query consulta = consultaLivro(proprietarioId, livroId);
        Instant agora = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Anotacao anotacao = new Anotacao(UUID.randomUUID().toString(), request.tipo(),
                request.conteudo().strip(), request.pagina(), agora, agora);
        Update update = new Update().push("anotacoes", anotacao);
        if (mongoOperations.updateFirst(consulta, update, Livro.class).getMatchedCount() == 0) {
            throw naoEncontrado();
        }
        return paraResponse(livroId, anotacao);
    }

    public List<AnotacaoResponse> listar(String proprietarioId, String livroId) {
        return anotacoes(buscarLivro(proprietarioId, livroId)).stream()
                .map(anotacao -> paraResponse(livroId, anotacao))
                .toList();
    }

    public AnotacaoResponse consultar(String proprietarioId, String livroId, String anotacaoId) {
        return paraResponse(livroId, buscarAnotacao(buscarLivro(proprietarioId, livroId), anotacaoId));
    }

    public AnotacaoResponse atualizar(
            String proprietarioId, String livroId, String anotacaoId, DadosAnotacaoRequest request) {
        Query consulta = consultaLivro(proprietarioId, livroId)
                .addCriteria(Criteria.where("anotacoes.anotacaoId").is(anotacaoId));
        Update update = new Update()
                .set("anotacoes.$.tipo", request.tipo())
                .set("anotacoes.$.conteudo", request.conteudo().strip())
                .set("anotacoes.$.pagina", request.pagina())
                .set("anotacoes.$.atualizadoEm", Instant.now());
        Livro atualizado = mongoOperations.findAndModify(
                consulta, update, FindAndModifyOptions.options().returnNew(true), Livro.class);
        if (atualizado == null) {
            throw naoEncontrado();
        }
        return paraResponse(livroId, buscarAnotacao(atualizado, anotacaoId));
    }

    public void excluir(String proprietarioId, String livroId, String anotacaoId) {
        Query consulta = consultaLivro(proprietarioId, livroId)
                .addCriteria(Criteria.where("anotacoes.anotacaoId").is(anotacaoId));
        Update update = new Update().pull("anotacoes", new Document("anotacaoId", anotacaoId));
        if (mongoOperations.updateFirst(consulta, update, Livro.class).getMatchedCount() == 0) {
            throw naoEncontrado();
        }
    }

    private Livro buscarLivro(String proprietarioId, String livroId) {
        livroService.validarProprietario(proprietarioId);
        return livroRepository.findByIdAndProprietarioId(livroId, proprietarioId)
                .orElseThrow(this::naoEncontrado);
    }

    private Query consultaLivro(String proprietarioId, String livroId) {
        livroService.validarProprietario(proprietarioId);
        return Query.query(Criteria.where("id").is(livroId).and("proprietarioId").is(proprietarioId));
    }

    private Anotacao buscarAnotacao(Livro livro, String anotacaoId) {
        return anotacoes(livro).stream()
                .filter(anotacao -> anotacao.anotacaoId().equals(anotacaoId))
                .findFirst().orElseThrow(this::naoEncontrado);
    }

    private List<Anotacao> anotacoes(Livro livro) {
        return livro.getAnotacoes() == null ? List.of() : livro.getAnotacoes();
    }

    private ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    private AnotacaoResponse paraResponse(String livroId, Anotacao anotacao) {
        return new AnotacaoResponse(anotacao.anotacaoId(), livroId, anotacao.tipo(), anotacao.conteudo(),
                anotacao.pagina(), anotacao.criadoEm(), anotacao.atualizadoEm());
    }
}
