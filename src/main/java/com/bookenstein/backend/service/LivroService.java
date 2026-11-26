package com.bookenstein.backend.service;

import com.bookenstein.backend.dto.CadastroLivroRequest;
import com.bookenstein.backend.dto.LivroResponse;
import com.bookenstein.backend.model.Livro;
import com.bookenstein.backend.repository.LivroRepository;
import com.bookenstein.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;

    public LivroResponse cadastrar(String proprietarioId, CadastroLivroRequest request) {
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

    public List<LivroResponse> listar(String proprietarioId) {
        validarProprietario(proprietarioId);
        return livroRepository.findByProprietarioId(proprietarioId).stream()
                .map(this::paraResponse)
                .toList();
    }

    public LivroResponse consultar(String proprietarioId, String livroId) {
        validarProprietario(proprietarioId);
        return livroRepository.findByIdAndProprietarioId(livroId, proprietarioId)
                .map(this::paraResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Livro não encontrado"));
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
