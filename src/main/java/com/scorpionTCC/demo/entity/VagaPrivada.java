
package com.scorpionTCC.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "solicitacao")
public class VagaPrivada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitacao")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_contratante")
    private Contratante idContratante;

    @ManyToOne
    @JoinColumn(name = "id_prestador")
    private PrestadorServico idPrestadorDeServico;

    @Column(name = "especificacao_solicitacao", length = 255)
    private String especificacaoSolicitacao;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    @Column(name = "duracao", length = 50)
    private String duracao;

    @Column(name = "valor", precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "local_servico", length = 255)
    private String localServico;

    @Column(name = "status_solicitacao", length = 20)
    private String statusSolicitacao = "PENDENTE";
}
