package com.estudo.modelo.controller;

import com.estudo.modelo.dto.*;
import com.estudo.modelo.entity.StatusRegistro;
import com.estudo.modelo.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/registros") // ADAPTE 13: rotas conforme enunciado.
public class RegistroController {
    private final RegistroService service;
    public RegistroController(RegistroService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResponse cadastrar(@Valid @RequestBody RegistroRequest request) {
        return service.cadastrar(request);
    }
    @GetMapping
    public List<RegistroResponse> listar(@RequestParam(required = false) Long recursoId,
                                         @RequestParam(required = false) StatusRegistro status) {
        return service.listar(recursoId, status);
    }
    @GetMapping("/{id}")
    public RegistroResponse buscar(@PathVariable Long id) { return service.buscar(id); }
    @PutMapping("/{id}")
    public RegistroResponse atualizar(@PathVariable Long id, @Valid @RequestBody RegistroRequest request) {
        return service.atualizar(id, request);
    }
    @PatchMapping("/{id}/cancelamento")
    public CancelamentoResponse cancelar(@PathVariable Long id) { return service.cancelar(id); }
}
