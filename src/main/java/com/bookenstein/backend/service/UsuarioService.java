package com.bookenstein.backend.service;

import com.bookenstein.backend.dto.AlterarSenhaRequest;
import com.bookenstein.backend.dto.AtualizarPerfilRequest;
import com.bookenstein.backend.dto.PerfilResponse;
import com.bookenstein.backend.model.Usuario;
import com.bookenstein.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final MongoOperations mongoOperations;
    private final PasswordEncoder passwordEncoder;

    public PerfilResponse consultarPerfil(String usuarioId) {
        return paraPerfil(buscarUsuario(usuarioId));
    }

    public PerfilResponse atualizarPerfil(String usuarioId, AtualizarPerfilRequest request) {
        validarId(usuarioId);
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Update alteracoes = new Update().set("nome", request.nome().trim()).set("email", email);

        try {
            Usuario atualizado = mongoOperations.findAndModify(
                    Query.query(Criteria.where("id").is(usuarioId)), alteracoes,
                    FindAndModifyOptions.options().returnNew(true), Usuario.class);
            if (atualizado == null) {
                throw usuarioNaoEncontrado();
            }
            return paraPerfil(atualizado);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado", ex);
        }
    }

    public void alterarSenha(String usuarioId, AlterarSenhaRequest request) {
        Usuario usuario = buscarUsuario(usuarioId);
        if (!passwordEncoder.matches(request.senhaAtual(), usuario.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha atual incorreta");
        }
        if (request.novaSenha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A nova senha deve ter no máximo 72 bytes em UTF-8");
        }

        Query consulta = Query.query(Criteria.where("id").is(usuarioId)
                .and("senhaHash").is(usuario.getSenhaHash()));
        Update alteracao = new Update().set("senhaHash", passwordEncoder.encode(request.novaSenha()));
        if (mongoOperations.updateFirst(consulta, alteracao, Usuario.class).getMatchedCount() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A conta mudou. Tente novamente");
        }
    }

    private void validarId(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }

    private Usuario buscarUsuario(String usuarioId) {
        validarId(usuarioId);
        return usuarioRepository.findById(usuarioId).orElseThrow(this::usuarioNaoEncontrado);
    }

    private ResponseStatusException usuarioNaoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado");
    }

    private PerfilResponse paraPerfil(Usuario usuario) {
        return new PerfilResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
