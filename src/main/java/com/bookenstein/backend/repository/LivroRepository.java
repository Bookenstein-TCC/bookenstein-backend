package com.bookenstein.backend.repository;

import com.bookenstein.backend.model.Livro;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LivroRepository extends MongoRepository<Livro, String> {
    List<Livro> findByProprietarioId(String proprietarioId);
}
