package com.fabiogomesrocha.appManagerScan.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreditoUpdateRequest(
        @NotBlank String nome,
        @NotNull @Min(1) Integer creditosAdicionar
) {}