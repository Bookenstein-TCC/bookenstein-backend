package com.bookenstein.backend.controller;

import com.bookenstein.backend.model.Usuario;
import com.bookenstein.backend.repository.UsuarioRepository;
import com.bookenstein.backend.service.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UsuarioControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TokenService tokenService;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @DynamicPropertySource
    static void configurarChaveJwt(DynamicPropertyRegistry registry) {
        byte[] chave = new byte[32];
        new SecureRandom().nextBytes(chave);
        String chaveBase64 = Base64.getEncoder().encodeToString(chave);
        registry.add("app.jwt.secret", () -> chaveBase64);
    }

    @Test
    void retornaSomenteOsDadosDaContaIdentificadaPeloToken() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId("usuario-1");
        usuario.setNome("Leitora");
        usuario.setEmail("leitora@example.test");
        usuario.setSenhaHash("hash-ficticio");
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.of(usuario));

        mockMvc.perform(get("/api/usuarios/me")
                        .param("id", "outro-usuario")
                        .header("Authorization", "Bearer " + tokenService.gerarToken(usuario)))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                            "id": "usuario-1",
                            "nome": "Leitora",
                            "email": "leitora@example.test"
                        }
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void rejeitaRequisicaoSemToken() throws Exception {
        mockMvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.instance").value("/api/usuarios/me"));
    }

    @Test
    void informaCampoInvalidoNaEdicaoDoPerfil() throws Exception {
        mockMvc.perform(put("/api/usuarios/me")
                        .header("Authorization", gerarBearerDeTeste())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Leitora\",\"email\":\"invalido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.erros[0].campo").value("email"))
                .andExpect(jsonPath("$.erros[0].valor").doesNotExist());
    }

    @Test
    void informaCampoInvalidoNaTrocaDeSenha() throws Exception {
        mockMvc.perform(patch("/api/usuarios/me/senha")
                        .header("Authorization", gerarBearerDeTeste())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"senha-ficticia\",\"novaSenha\":\"curta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("novaSenha"))
                .andExpect(jsonPath("$.erros[0].valor").doesNotExist());
    }

    private String gerarBearerDeTeste() {
        Usuario usuario = new Usuario();
        usuario.setId("usuario-1");
        return "Bearer " + tokenService.gerarToken(usuario);
    }

    @Test
    void rejeitaTokenMalformado() throws Exception {
        mockMvc.perform(get("/api/usuarios/me")
                        .header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void retornaNaoEncontradoSeAContaNaoExisteMais() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId("usuario-removido");
        when(usuarioRepository.findById(usuario.getId())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/me")
                        .header("Authorization", "Bearer " + tokenService.gerarToken(usuario)))
                .andExpect(status().isNotFound());
    }
}
