package com.bookenstein.backend.repository;

import com.bookenstein.backend.model.Livro;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LivroRepository extends MongoRepository<Livro, String> {
}
