package com.bookenstein.backend.repository;

import com.bookenstein.backend.model.Livro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.Optional;
import java.util.regex.Pattern;

public interface LivroRepository extends MongoRepository<Livro, String> {
    Page<Livro> findByProprietarioId(String proprietarioId, Pageable pageable);

    @Query("{ 'proprietarioId': ?0, '$or': [ { 'titulo': ?1 }, { 'autor': ?1 } ] }")
    Page<Livro> buscarPorTituloOuAutor(String proprietarioId, Pattern termo, Pageable pageable);

    Optional<Livro> findByIdAndProprietarioId(String id, String proprietarioId);

    long deleteByIdAndProprietarioId(String id, String proprietarioId);
}
