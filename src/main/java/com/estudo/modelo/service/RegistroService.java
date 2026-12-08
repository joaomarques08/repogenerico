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
public class RegistroService {
    private final RegistroRepository repository;
    private final RecursoRepository recursoRepository;

    public RegistroService(RegistroRepository repository, RecursoRepository recursoRepository) {
        this.repository = repository;
        this.recursoRepository = recursoRepository;
    }

    public RegistroResponse cadastrar(RegistroRequest request) {
        Recurso recurso = encontrarRecurso(request.recursoId());
        validar(request, recurso, null);
        Registro registro = new Registro();
        preencher(registro, request, recurso);
        registro.setStatus(StatusRegistro.ATIVO); // ADAPTE 7: status inicial.
        return converter(repository.save(registro));
    }

    public List<RegistroResponse> listar(Long recursoId, StatusRegistro status) {
        List<Registro> lista;
        if (recursoId != null && status != null) {
            lista = repository.findByRecurso_IdAndStatus(recursoId, status);
        } else if (recursoId != null) {
            lista = repository.findByRecurso_Id(recursoId);
        } else if (status != null) {
            lista = repository.findByStatus(status);
        } else {
            lista = repository.findAll();
        }
        return lista.stream().map(this::converter).toList();
    }

    public RegistroResponse buscar(Long id) {
        return converter(encontrar(id));
    }

    public RegistroResponse atualizar(Long id, RegistroRequest request) {
        Registro registro = encontrar(id);
        Recurso recurso = encontrarRecurso(request.recursoId());
        validar(request, recurso, id);
        // ADAPTE 8: se houver restrições ao PUT por status, verifique aqui.
        preencher(registro, request, recurso);
        // Não cria outro registro nem muda o status.
        return converter(repository.save(registro));
    }

    public CancelamentoResponse cancelar(Long id) {
        Registro registro = encontrar(id);
        // ADAPTE 9: transições de estado e efeitos colaterais.
        if (registro.getStatus() != StatusRegistro.ATIVO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Status não permite cancelamento");
        }
        registro.setStatus(StatusRegistro.CANCELADO);
        registro = repository.save(registro);
        return new CancelamentoResponse(registro.getId(), registro.getResponsavel(), registro.getStatus());
    }

    private Registro encontrar(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado"));
    }

    private Recurso encontrarRecurso(Long id) {
        return recursoRepository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado"));
    }

    private void validar(RegistroRequest request, Recurso recurso, Long ignorarId) {
        if (!recurso.getAtivo()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recurso inativo");
        }
        // ADAPTE 10: regras específicas de POST e PUT.
        // ignorarId = null no POST; ID atual no PUT.
        // Exemplos de conflito, capacidade e disponibilidade estão no README.
    }

    private void preencher(Registro registro, RegistroRequest request, Recurso recurso) {
        registro.setResponsavel(request.responsavel());
        registro.setDescricao(request.descricao());
        registro.setRecurso(recurso);
        // ADAPTE 11: copie os novos campos; preserve ID e status.
    }

    private RegistroResponse converter(Registro registro) {
        Recurso recurso = registro.getRecurso();
        return new RegistroResponse(registro.getId(), registro.getResponsavel(), registro.getDescricao(),
                registro.getStatus(), new RecursoResponse(recurso.getId(), recurso.getNome(), recurso.getAtivo()));
    }
}
