package com.estudo.modelo.controller;

import com.estudo.modelo.dto.*;
import com.estudo.modelo.service.RecursoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/recursos") // ADAPTE 12: rota da entidade principal.
public class RecursoController {
    private final RecursoService service;
    public RecursoController(RecursoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecursoResponse cadastrar(@Valid @RequestBody RecursoRequest request) {
        return service.cadastrar(request);
    }
    @GetMapping
    public List<RecursoResponse> listar() { return service.listar(); }
    @GetMapping("/{id}")
    public RecursoResponse buscar(@PathVariable Long id) { return service.buscar(id); }
}
