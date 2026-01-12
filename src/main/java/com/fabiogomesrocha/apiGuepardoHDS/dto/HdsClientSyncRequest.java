package com.fabiogomesrocha.apiGuepardoHDS.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record HdsClientSyncRequest(
        @NotBlank String nome,
        @NotBlank @Email String email,
        String empresa,
        String telefone,
        @NotNull @PositiveOrZero Integer creditos
) {}
