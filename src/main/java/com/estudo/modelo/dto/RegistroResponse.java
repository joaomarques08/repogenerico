package com.estudo.modelo.dto;

import jakarta.validation.constraints.*;
import com.estudo.modelo.entity.StatusRegistro;

// ADAPTE 5: campos, validações e formato de entrada/saída.
public record RegistroResponse(
    Long id, String responsavel, String descricao,
    StatusRegistro status, RecursoResponse recurso
) {}
