package com.bookenstein.backend.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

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
    private String editora;
    private String idioma;
    private String isbn;
    private String descricao;
    private List<String> generos;
    private Integer totalPaginas;
    private LocalDate inicioLeitura;
    private LocalDate conclusaoLeitura;
    private Integer nota;
    private Integer paginaAtual;
    private Instant criadoEm;
    private Instant atualizadoEm;
    private List<Anotacao> anotacoes;
}
