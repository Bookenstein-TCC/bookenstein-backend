package com.bookenstein.backend.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "livros")
@Getter
@Setter
@NoArgsConstructor
public class Livro {

    @Id
    private String id;
    private String proprietarioId;
    private String titulo;
    private String autor;
    private FormatoLivro formato;
    private PosseLivro posse;
    private StatusLeitura statusLeitura;
    private boolean favorito;
}
