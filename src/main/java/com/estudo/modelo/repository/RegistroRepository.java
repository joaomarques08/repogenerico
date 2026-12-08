package com.estudo.modelo.repository;

import com.estudo.modelo.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistroRepository extends JpaRepository<Registro, Long> {
    List<Registro> findByRecurso_Id(Long recursoId);
    List<Registro> findByStatus(StatusRegistro status);
    List<Registro> findByRecurso_IdAndStatus(Long recursoId, StatusRegistro status);
    // ADAPTE 4: consultas específicas (datas, quantidade, disponibilidade).
}
