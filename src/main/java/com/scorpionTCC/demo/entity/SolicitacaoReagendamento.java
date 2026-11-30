
package com.scorpionTCC.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "solicitacao_reagendamento")
public class SolicitacaoReagendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reagendamento")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_agendamento", nullable = false)
    private Agendamento agendamento;

    @Column(name = "nova_data_hora", nullable = false)
    private LocalDateTime novaDataHora;

    @Column(name = "status_reagendamento", nullable = false)
    private String statusReagendamento = "PENDENTE";

    @Column(name = "data_solicitacao", insertable = false, updatable = false)
    private LocalDateTime dataSolicitacao;
}

