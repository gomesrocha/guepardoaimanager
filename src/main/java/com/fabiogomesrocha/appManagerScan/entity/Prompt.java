package com.fabiogomesrocha.appManagerScan.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

@Entity
@Table(name = "prompts")
public class Prompt extends PanacheEntity {

    @Size(max = 255)
    @NotNull
    @Column(name = "nome", nullable = false)
    public String nome;

    @NotNull
    @Column(name = "tipo_documento", nullable = false, columnDefinition = "tipodocumentoenum")
    public String tipoDocumento;

    @Size(max = 10000)
    @NotNull
    @Column(name = "prompt_text", nullable = false, length = 10000)
    public String promptText;

    @Size(max = 5000)
    @Column(name = "prompt_system", length = 5000)
    public String promptSystem;

    @NotNull
    @Column(name = "provider_preferido", nullable = false, columnDefinition = "providerenum")
    public String providerPreferido;

    @NotNull
    @Column(name = "temperatura", nullable = false)
    public Double temperatura;

    @NotNull
    @Column(name = "max_tokens", nullable = false)
    public Integer maxTokens;

    @Size(max = 20)
    @NotNull
    @Column(name = "versao", nullable = false, length = 20)
    public String versao;

    @Size(max = 1000)
    @Column(name = "descricao", length = 1000)
    public String descricao;

    @NotNull
    @Column(name = "ativo", nullable = false)
    public Boolean ativo;

    @NotNull
    @Column(name = "data_criacao", nullable = false)
    public Instant dataCriacao;

    @NotNull
    @Column(name = "data_atualizacao", nullable = false)
    public Instant dataAtualizacao;

    @Size(max = 255)
    @Column(name = "criado_por")
    public String criadoPor;
}
