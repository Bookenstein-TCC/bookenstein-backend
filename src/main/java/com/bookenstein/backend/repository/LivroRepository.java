package com.bookenstein.backend.repository;

import com.bookenstein.backend.model.Livro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface LivroRepository extends MongoRepository<Livro, String> {
    Page<Livro> findByProprietarioId(String proprietarioId, Pageable pageable);

    Optional<Livro> findByIdAndProprietarioId(String id, String proprietarioId);

    long deleteByIdAndProprietarioId(String id, String proprietarioId);
}
