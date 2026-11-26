package com.bookenstein.backend.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@NoArgsConstructor
@Setter
@Getter
@Document(collection = "usuarios")
public class Usuario {

    @Id
    private String id;
    private String nome;
    @Indexed(unique = true)
    private String email;
    private String senhaHash;
}
