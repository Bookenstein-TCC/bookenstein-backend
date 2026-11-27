package com.bookenstein.backend.controller;

import com.bookenstein.backend.model.Livro;
import com.bookenstein.backend.model.Usuario;
import com.bookenstein.backend.repository.LivroRepository;
import com.bookenstein.backend.repository.UsuarioRepository;
import com.bookenstein.backend.service.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LivroControllerTests {

    private static final String USUARIO_ID = "usuario-1";
    private static final String LIVRO_VALIDO = """
            {
                "titulo": "  Dom Casmurro  ",
                "autor": "Machado de Assis",
                "formato": "FISICO",
                "posse": "DESEJO_ADQUIRIR",
                "statusLeitura": "LENDO"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TokenService tokenService;

    @MockitoBean
    private LivroRepository livroRepository;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoSpyBean
    private MongoTemplate mongoOperations;

    @Test
    void cadastraLivroComProprietarioDoToken() throws Exception {
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        when(livroRepository.save(any(Livro.class))).thenAnswer(invocacao -> {
            Livro livro = invocacao.getArgument(0);
            livro.setId("livro-1");
            return livro;
        });

        mockMvc.perform(post("/api/livros")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_VALIDO.replaceFirst("\\{", "{\"proprietarioId\": \"outro-usuario\",")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("livro-1"))
                .andExpect(jsonPath("$.proprietarioId").value(USUARIO_ID))
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$.posse").value("DESEJO_ADQUIRIR"))
                .andExpect(jsonPath("$.statusLeitura").value("LENDO"))
                .andExpect(jsonPath("$.favorito").value(false));

        ArgumentCaptor<Livro> livroSalvo = ArgumentCaptor.forClass(Livro.class);
        verify(livroRepository).save(livroSalvo.capture());
        assertThat(livroSalvo.getValue().getProprietarioId()).isEqualTo(USUARIO_ID);
    }

    @Test
    void rejeitaRequisicaoSemToken() throws Exception {
        mockMvc.perform(post("/api/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_VALIDO))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(livroRepository);
    }

    @Test
    void rejeitaRequisicaoSemCamposObrigatorios() throws Exception {
        mockMvc.perform(post("/api/livros")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(livroRepository);
    }

    @Test
    void rejeitaTokenDeContaInexistente() throws Exception {
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(false);

        mockMvc.perform(post("/api/livros")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_VALIDO))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(livroRepository);
    }

    @Test
    void listaLivrosDaContaDoToken() throws Exception {
        Livro livro = new Livro();
        livro.setId("livro-1");
        livro.setProprietarioId(USUARIO_ID);
        livro.setTitulo("Dom Casmurro");
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        PageRequest paginacao = PageRequest.of(1, 2, Sort.by("id"));
        when(livroRepository.findByProprietarioId(USUARIO_ID, paginacao))
                .thenReturn(new PageImpl<>(List.of(livro), paginacao, 3));

        mockMvc.perform(get("/api/livros")
                        .param("proprietarioId", "outra-conta")
                        .param("pagina", "1")
                        .param("tamanho", "2")
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andExpect(jsonPath("$.itens[0].id").value("livro-1"))
                .andExpect(jsonPath("$.itens[0].proprietarioId").value(USUARIO_ID))
                .andExpect(jsonPath("$.pagina").value(1))
                .andExpect(jsonPath("$.tamanho").value(2))
                .andExpect(jsonPath("$.totalItens").value(3))
                .andExpect(jsonPath("$.totalPaginas").value(2));

        verify(livroRepository).findByProprietarioId(USUARIO_ID, paginacao);
    }

    @Test
    void retornaListaVaziaSeAContaNaoTemLivros() throws Exception {
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        PageRequest paginacao = PageRequest.of(0, 20, Sort.by("id"));
        when(livroRepository.findByProprietarioId(USUARIO_ID, paginacao))
                .thenReturn(Page.empty(paginacao));

        mockMvc.perform(get("/api/livros")
                        .param("busca", "   ")
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(0))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(20))
                .andExpect(jsonPath("$.totalItens").value(0))
                .andExpect(jsonPath("$.totalPaginas").value(0));
    }

    @Test
    void buscaTermoLiteralNaBibliotecaDaConta() throws Exception {
        PageRequest paginacao = PageRequest.of(0, 2, Sort.by("id"));
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        when(livroRepository.buscarPorTituloOuAutor(eq(USUARIO_ID), any(Pattern.class), eq(paginacao)))
                .thenReturn(Page.empty(paginacao));

        mockMvc.perform(get("/api/livros")
                        .param("busca", "  Machado.*  ")
                        .param("tamanho", "2")
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(0));

        ArgumentCaptor<Pattern> termo = ArgumentCaptor.forClass(Pattern.class);
        verify(livroRepository).buscarPorTituloOuAutor(eq(USUARIO_ID), termo.capture(), eq(paginacao));
        assertThat(termo.getValue().matcher("Autor MACHADO.*").find()).isTrue();
        assertThat(termo.getValue().matcher("Machado de Assis").find()).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"-1, 20", "0, 0", "0, 101"})
    void rejeitaPaginacaoForaDosLimites(String pagina, String tamanho) throws Exception {
        mockMvc.perform(get("/api/livros")
                        .param("pagina", pagina)
                        .param("tamanho", tamanho)
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(livroRepository);
    }

    @Test
    void rejeitaListagemSemToken() throws Exception {
        mockMvc.perform(get("/api/livros"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(livroRepository);
    }

    @Test
    void retornaLivroDaContaDoTokenPeloId() throws Exception {
        Livro livro = new Livro();
        livro.setId("livro-1");
        livro.setProprietarioId(USUARIO_ID);
        livro.setTitulo("Dom Casmurro");
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        when(livroRepository.findByIdAndProprietarioId("livro-1", USUARIO_ID))
                .thenReturn(Optional.of(livro));

        mockMvc.perform(get("/api/livros/{id}", "livro-1")
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("livro-1"))
                .andExpect(jsonPath("$.proprietarioId").value(USUARIO_ID))
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro"));
    }

    @Test
    void retorna404QuandoOLivroNaoEstaNaBibliotecaDaConta() throws Exception {
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        when(livroRepository.findByIdAndProprietarioId("livro-2", USUARIO_ID))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/livros/{id}", "livro-2")
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isNotFound());

        verify(livroRepository).findByIdAndProprietarioId("livro-2", USUARIO_ID);
    }

    @Test
    void rejeitaConsultaPorIdSemToken() throws Exception {
        mockMvc.perform(get("/api/livros/{id}", "livro-1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(livroRepository);
    }

    @Test
    void atualizaLivroDaContaDoToken() throws Exception {
        Livro livro = new Livro();
        livro.setId("livro-1");
        livro.setProprietarioId(USUARIO_ID);
        livro.setTitulo("Dom Casmurro");
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        doReturn(livro).when(mongoOperations).findAndModify(
                any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Livro.class));

        mockMvc.perform(put("/api/livros/{id}", "livro-1")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("livro-1"))
                .andExpect(jsonPath("$.proprietarioId").value(USUARIO_ID))
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro"));

        ArgumentCaptor<Query> consulta = ArgumentCaptor.forClass(Query.class);
        verify(mongoOperations).findAndModify(
                consulta.capture(), any(Update.class), any(FindAndModifyOptions.class), eq(Livro.class));
        assertThat(consulta.getValue().getQueryObject())
                .containsEntry("id", "livro-1")
                .containsEntry("proprietarioId", USUARIO_ID);
    }

    @Test
    void rejeitaEdicaoComCamposObrigatoriosAusentes() throws Exception {
        mockMvc.perform(put("/api/livros/{id}", "livro-1")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(mongoOperations, never()).findAndModify(
                any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Livro.class));
    }

    @Test
    void retorna404AoEditarLivroForaDaBiblioteca() throws Exception {
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        doReturn(null).when(mongoOperations).findAndModify(
                any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Livro.class));

        mockMvc.perform(put("/api/livros/{id}", "livro-2")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LIVRO_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluiLivroDaContaDoToken() throws Exception {
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        when(livroRepository.deleteByIdAndProprietarioId("livro-1", USUARIO_ID)).thenReturn(1L);

        mockMvc.perform(delete("/api/livros/{id}", "livro-1")
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(livroRepository).deleteByIdAndProprietarioId("livro-1", USUARIO_ID);
    }

    @Test
    void retorna404AoExcluirLivroForaDaBiblioteca() throws Exception {
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);

        mockMvc.perform(delete("/api/livros/{id}", "livro-2")
                        .header("Authorization", gerarCabecalhoBearer()))
                .andExpect(status().isNotFound());

        verify(livroRepository).deleteByIdAndProprietarioId("livro-2", USUARIO_ID);
    }

    @Test
    void rejeitaExclusaoSemToken() throws Exception {
        mockMvc.perform(delete("/api/livros/{id}", "livro-1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(livroRepository);
    }

    @Test
    void calculaPercentualDoProgressoAtualizado() throws Exception {
        Livro livro = new Livro();
        livro.setId("livro-1");
        livro.setTotalPaginas(500);
        livro.setPaginaAtual(250);
        when(usuarioRepository.existsById(USUARIO_ID)).thenReturn(true);
        doReturn(livro).when(mongoOperations).findAndModify(
                any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Livro.class));

        mockMvc.perform(patch("/api/livros/{id}/progresso", "livro-1")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paginaAtual\":250}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paginaAtual").value(250))
                .andExpect(jsonPath("$.progresso").value(50.0));
    }

    @Test
    void rejeitaPaginaNegativaNoProgresso() throws Exception {
        mockMvc.perform(patch("/api/livros/{id}/progresso", "livro-1")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paginaAtual\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("paginaAtual"));

        verify(mongoOperations, never()).findAndModify(
                any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Livro.class));
    }

    @Test
    void informaCampoInvalidoAoCadastrarAnotacao() throws Exception {
        mockMvc.perform(post("/api/livros/{livroId}/anotacoes", "livro-1")
                        .header("Authorization", gerarCabecalhoBearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"CITACAO\",\"conteudo\":\"Trecho\",\"pagina\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("pagina"));

        verifyNoInteractions(livroRepository);
    }

    private String gerarCabecalhoBearer() {
        Usuario usuario = new Usuario();
        usuario.setId(USUARIO_ID);
        return "Bearer " + tokenService.gerarToken(usuario);
    }
}
