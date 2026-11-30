
package com.scorpionTCC.demo.repository;

import com.scorpionTCC.demo.entity.SolicitacaoReagendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitacaoReagendamentoRepository
        extends JpaRepository<SolicitacaoReagendamento, Long> {

    // Solicitações recebidas pelo contratante
    List<SolicitacaoReagendamento>
    findByAgendamento_IdContratante_Id(Long idContratante);

    // Solicitações enviadas pelo prestador
    List<SolicitacaoReagendamento>
    findByAgendamento_IdPrestadorDeServico_Id(Long idPrestador);

    // Verifica se já existe pedido pendente
    boolean existsByAgendamento_IdAndStatusReagendamento(
            Long idAgendamento,
            String statusReagendamento
    );
}
