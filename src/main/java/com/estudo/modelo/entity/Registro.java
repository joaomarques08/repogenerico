package com.estudo.modelo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "registros")
public class Registro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String responsavel;
    @Column(nullable = false)
    private String descricao;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusRegistro status;
    @ManyToOne(optional = false)
    @JoinColumn(name = "recurso_id", nullable = false)
    private Recurso recurso;
    // ADAPTE 3: novos campos da entidade dependente.

    public Registro() {}
    public Long getId() { return id; }
    public String getResponsavel() { return responsavel; }
    public void setResponsavel(String responsavel) { this.responsavel = responsavel; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public StatusRegistro getStatus() { return status; }
    public void setStatus(StatusRegistro status) { this.status = status; }
    public Recurso getRecurso() { return recurso; }
    public void setRecurso(Recurso recurso) { this.recurso = recurso; }
}
