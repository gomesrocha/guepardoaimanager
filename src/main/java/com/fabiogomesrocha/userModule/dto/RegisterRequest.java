package com.fabiogomesrocha.userModule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "username obrigatório")
        @Size(max = 120, message = "username deve ter no máximo 120 caracteres")
        String username,

        @NotBlank(message = "password obrigatório")
        @Size(min = 8, max = 255, message = "password deve ter entre 8 e 255 caracteres")
        String password,

        @NotNull(message = "tenantId obrigatório")
        Long tenantId
) {}
