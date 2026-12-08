package com.estudo.modelo.service;

import com.estudo.modelo.dto.*;
import com.estudo.modelo.entity.*;
import com.estudo.modelo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class RecursoService {
    private final RecursoRepository repository;
    public RecursoService(RecursoRepository repository) {
        this.repository = repository;
    }

    public RecursoResponse cadastrar(RecursoRequest request) {
        Recurso recurso = new Recurso();
        recurso.setNome(request.nome());
        recurso.setAtivo(request.ativo());
        // ADAPTE 6: copie os demais campos do request.
        return converter(repository.save(recurso));
    }

    public List<RecursoResponse> listar() {
        return repository.findAll().stream().map(this::converter).toList();
    }

    public RecursoResponse buscar(Long id) {
        return converter(encontrar(id));
    }

    public Recurso encontrar(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado"));
    }

    public RecursoResponse converter(Recurso recurso) {
        return new RecursoResponse(recurso.getId(), recurso.getNome(), recurso.getAtivo());
    }
}
