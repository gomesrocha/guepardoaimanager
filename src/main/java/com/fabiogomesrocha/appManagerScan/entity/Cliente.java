package com.fabiogomesrocha.appManagerScan.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

@Entity
@Table(name = "clientes")
public class Cliente extends PanacheEntity {

    @Size(max = 255)
    @NotNull
    @Column(name = "nome", nullable = false)
    public String nome;

    @Size(max = 255)
    @NotNull
    @Column(name = "email", nullable = false)
    public String email;

    @Size(max = 255)
    @Column(name = "empresa")
    public String empresa;

    @Size(max = 50)
    @Column(name = "telefone", length = 50)
    public String telefone;

    @NotNull
    @Column(name = "creditos_disponiveis", nullable = false)
    public Integer creditosDisponiveis;

    @NotNull
    @Column(name = "creditos_totais_comprados", nullable = false)
    public Integer creditosTotaisComprados;

    @NotNull
    @Column(name = "creditos_utilizados", nullable = false)
    public Integer creditosUtilizados;

    @NotNull
    @Column(name = "status", nullable = false, columnDefinition = "statusenum")
    public String status;

    @NotNull
    @Column(name = "data_criacao", nullable = false)
    public Instant dataCriacao;

    @NotNull
    @Column(name = "data_atualizacao", nullable = false)
    public Instant dataAtualizacao;

    @Column(name = "ultimo_uso")
    public Instant ultimoUso;

    // No JPA, "length = Integer.MAX_VALUE" costuma não ser ideal.
    // Se isso for um TEXT no Postgres, prefira @Lob ou columnDefinition="text".
    @NotNull
    @Column(name = "api_key", nullable = false, columnDefinition = "text")
    public String apiKey;
}
