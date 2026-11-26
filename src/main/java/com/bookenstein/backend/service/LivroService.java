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

@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;

    public LivroResponse cadastrar(String proprietarioId, CadastroLivroRequest request) {
        if (proprietarioId == null || proprietarioId.isBlank()
                || !usuarioRepository.existsById(proprietarioId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        Livro livro = new Livro();
        livro.setProprietarioId(proprietarioId);
        livro.setTitulo(request.titulo().strip());
        livro.setAutor(request.autor().strip());
        livro.setFormato(request.formato());
        livro.setPosse(request.posse());
        livro.setStatusLeitura(request.statusLeitura());
        livro.setFavorito(Boolean.TRUE.equals(request.favorito()));

        Livro salvo = livroRepository.save(livro);
        return new LivroResponse(
                salvo.getId(),
                salvo.getProprietarioId(),
                salvo.getTitulo(),
                salvo.getAutor(),
                salvo.getFormato(),
                salvo.getPosse(),
                salvo.getStatusLeitura(),
                salvo.isFavorito()
        );
    }
}
