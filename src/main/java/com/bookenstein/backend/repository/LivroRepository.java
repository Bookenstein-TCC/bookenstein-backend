package com.bookenstein.backend.repository;

import com.bookenstein.backend.model.Livro;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends MongoRepository<Livro, String> {
    List<Livro> findByProprietarioId(String proprietarioId);

    Optional<Livro> findByIdAndProprietarioId(String id, String proprietarioId);

    long deleteByIdAndProprietarioId(String id, String proprietarioId);
}
