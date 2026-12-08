package com.estudo.modelo.repository;

import com.estudo.modelo.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecursoRepository extends JpaRepository<Recurso, Long> {
}
