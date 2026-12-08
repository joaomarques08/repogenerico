package com.estudo.modelo.dto;

import jakarta.validation.constraints.*;
import com.estudo.modelo.entity.StatusRegistro;

// ADAPTE 5: campos, validações e formato de entrada/saída.
public record RegistroRequest(
    @NotBlank @Size(max = 255) String responsavel,
    @NotBlank @Size(max = 255) String descricao,
    @NotNull @Positive Long recursoId
) {}
