package com.bookenstein.backend.controller;

import com.bookenstein.backend.model.Livro;
import com.bookenstein.backend.model.Usuario;
import com.bookenstein.backend.repository.LivroRepository;
import com.bookenstein.backend.repository.UsuarioRepository;
import com.bookenstein.backend.service.TokenService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    private String gerarCabecalhoBearer() {
        Usuario usuario = new Usuario();
        usuario.setId(USUARIO_ID);
        return "Bearer " + tokenService.gerarToken(usuario);
    }
}
