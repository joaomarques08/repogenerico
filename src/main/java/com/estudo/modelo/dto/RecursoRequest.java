package com.estudo.modelo.dto;

import jakarta.validation.constraints.*;
import com.estudo.modelo.entity.StatusRegistro;

// ADAPTE 5: campos, validações e formato de entrada/saída.
public record RecursoRequest(
    @NotBlank @Size(max = 255) String nome,
    @NotNull Boolean ativo
) {}
