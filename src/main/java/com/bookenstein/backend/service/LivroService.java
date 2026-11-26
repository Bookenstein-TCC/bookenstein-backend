package com.bookenstein.backend.service;

import com.bookenstein.backend.dto.DadosLivroRequest;
import com.bookenstein.backend.dto.FiltrosLivros;
import com.bookenstein.backend.dto.LivroResponse;
import com.bookenstein.backend.dto.PaginaLivrosResponse;
import com.bookenstein.backend.model.Livro;
import com.bookenstein.backend.model.OrdenacaoLivros;
import com.bookenstein.backend.repository.LivroRepository;
import com.bookenstein.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final MongoOperations mongoOperations;

    public LivroResponse cadastrar(String proprietarioId, DadosLivroRequest request) {
        validarProprietario(proprietarioId);
        validarDatas(request);

        Livro livro = new Livro();
        livro.setProprietarioId(proprietarioId);
        livro.setTitulo(request.titulo().strip());
        livro.setAutor(request.autor().strip());
        livro.setFormato(request.formato());
        livro.setPosse(request.posse());
        livro.setStatusLeitura(request.statusLeitura());
        livro.setFavorito(Boolean.TRUE.equals(request.favorito()));
        livro.setEditora(request.editora());
        livro.setIdioma(request.idioma());
        livro.setIsbn(request.isbn());
        livro.setDescricao(request.descricao());
        livro.setGeneros(request.generos());
        livro.setTotalPaginas(request.totalPaginas());
        livro.setInicioLeitura(request.inicioLeitura());
        livro.setConclusaoLeitura(request.conclusaoLeitura());
        livro.setNota(request.nota());
        Instant agora = Instant.now();
        livro.setCriadoEm(agora);
        livro.setAtualizadoEm(agora);

        return paraResponse(livroRepository.save(livro));
    }

    public PaginaLivrosResponse listar(
            String proprietarioId, int pagina, int tamanho, String busca,
            FiltrosLivros filtros, OrdenacaoLivros ordenacao) {
        validarProprietario(proprietarioId);
        PageRequest paginacao = PageRequest.of(pagina, tamanho, ordenacao.sort());
        Page<Livro> livros;
        if (filtros.temFiltros()) {
            livros = listarComFiltros(proprietarioId, busca, filtros, paginacao);
        } else if (busca == null || busca.isBlank()) {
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

    private Page<Livro> listarComFiltros(
            String proprietarioId, String busca, FiltrosLivros filtros, PageRequest paginacao) {
        Query consulta = Query.query(Criteria.where("proprietarioId").is(proprietarioId));
        if (busca != null && !busca.isBlank()) {
            Pattern termo = Pattern.compile(Pattern.quote(busca.strip()), Pattern.CASE_INSENSITIVE);
            consulta.addCriteria(new Criteria().orOperator(
                    Criteria.where("titulo").regex(termo), Criteria.where("autor").regex(termo)));
        }
        adicionarFiltro(consulta, "statusLeitura", filtros.statusLeitura());
        adicionarFiltro(consulta, "formato", filtros.formato());
        adicionarFiltro(consulta, "posse", filtros.posse());
        adicionarFiltro(consulta, "favorito", filtros.favorito());
        if (filtros.genero() != null && !filtros.genero().isBlank()) {
            Pattern genero = Pattern.compile("^" + Pattern.quote(filtros.genero().strip()) + "$",
                    Pattern.CASE_INSENSITIVE);
            consulta.addCriteria(Criteria.where("generos").regex(genero));
        }
        long total = mongoOperations.count(consulta, Livro.class);
        List<Livro> livros = mongoOperations.find(Query.of(consulta).with(paginacao), Livro.class);
        return new PageImpl<>(livros, paginacao, total);
    }

    private void adicionarFiltro(Query consulta, String campo, Object valor) {
        if (valor != null) {
            consulta.addCriteria(Criteria.where(campo).is(valor));
        }
    }

    public LivroResponse consultar(String proprietarioId, String livroId) {
        validarProprietario(proprietarioId);
        return livroRepository.findByIdAndProprietarioId(livroId, proprietarioId)
                .map(this::paraResponse)
                .orElseThrow(this::livroNaoEncontrado);
    }

    public LivroResponse atualizar(String proprietarioId, String livroId, DadosLivroRequest request) {
        validarProprietario(proprietarioId);
        validarDatas(request);

        Query consulta = Query.query(Criteria.where("id").is(livroId)
                .and("proprietarioId").is(proprietarioId));
        int limite = request.totalPaginas() == null ? 0 : request.totalPaginas();
        consulta.addCriteria(new Criteria().orOperator(
                Criteria.where("paginaAtual").isNull(), Criteria.where("paginaAtual").lte(limite)));
        Update alteracoes = new Update()
                .set("titulo", request.titulo().strip())
                .set("autor", request.autor().strip())
                .set("formato", request.formato())
                .set("posse", request.posse())
                .set("statusLeitura", request.statusLeitura())
                .set("favorito", Boolean.TRUE.equals(request.favorito()))
                .set("editora", request.editora())
                .set("idioma", request.idioma())
                .set("isbn", request.isbn())
                .set("descricao", request.descricao())
                .set("generos", request.generos())
                .set("totalPaginas", request.totalPaginas())
                .set("inicioLeitura", request.inicioLeitura())
                .set("conclusaoLeitura", request.conclusaoLeitura())
                .set("nota", request.nota())
                .set("atualizadoEm", Instant.now());

        return atualizarLivro(consulta, alteracoes, proprietarioId, livroId,
                "O total de páginas não pode ser menor que a página atual");
    }

    public LivroResponse atualizarProgresso(String proprietarioId, String livroId, int paginaAtual) {
        validarProprietario(proprietarioId);
        Query consulta = Query.query(Criteria.where("id").is(livroId)
                .and("proprietarioId").is(proprietarioId)
                .and("totalPaginas").gte(Math.max(1, paginaAtual)));
        Update alteracoes = new Update().set("paginaAtual", paginaAtual)
                .set("atualizadoEm", Instant.now());
        return atualizarLivro(consulta, alteracoes, proprietarioId, livroId,
                "Informe um total de páginas válido e uma página atual dentro do livro");
    }

    private LivroResponse atualizarLivro(
            Query consulta, Update alteracoes, String proprietarioId, String livroId, String erroValidacao) {
        Livro atualizado = mongoOperations.findAndModify(
                consulta, alteracoes, FindAndModifyOptions.options().returnNew(true), Livro.class);
        if (atualizado == null) {
            if (livroRepository.findByIdAndProprietarioId(livroId, proprietarioId).isEmpty()) {
                throw livroNaoEncontrado();
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, erroValidacao);
        }

        return paraResponse(atualizado);
    }

    private void validarDatas(DadosLivroRequest request) {
        if (request.inicioLeitura() != null && request.conclusaoLeitura() != null
                && request.conclusaoLeitura().isBefore(request.inicioLeitura())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A conclusão não pode ser anterior ao início da leitura");
        }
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
        Integer total = livro.getTotalPaginas();
        int paginaAtual = livro.getPaginaAtual() == null ? 0 : livro.getPaginaAtual();
        Double progresso = total == null || total <= 0 ? null : paginaAtual * 100.0 / total;
        return new LivroResponse(
                livro.getId(),
                livro.getProprietarioId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getFormato(),
                livro.getPosse(),
                livro.getStatusLeitura(),
                livro.isFavorito(),
                livro.getEditora(),
                livro.getIdioma(),
                livro.getIsbn(),
                livro.getDescricao(),
                livro.getGeneros(),
                livro.getTotalPaginas(),
                livro.getInicioLeitura(),
                livro.getConclusaoLeitura(),
                livro.getNota(),
                paginaAtual,
                progresso,
                livro.getCriadoEm(),
                livro.getAtualizadoEm()
        );
    }
}
