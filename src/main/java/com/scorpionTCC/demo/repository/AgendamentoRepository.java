
package com.scorpionTCC.demo.repository;

import com.scorpionTCC.demo.entity.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;

@Repository
public interface AgendamentoRepository
        extends JpaRepository<Agendamento, Long> {

    // Verifica se uma vaga pública já gerou agendamento
    boolean existsByIdVaga_Id(Long idVaga);

    // Consulta os agendamentos de um prestador
    List<Agendamento> findByIdPrestadorDeServico_Id(
            Long idPrestador
    );

    // Verifica se uma vaga privada já gerou agendamento
    boolean existsByIdSolicitacao_Id(Long idSolicitacao);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Agendamento a WHERE a.id = :id")
    Optional<Agendamento> buscarParaAtualizar(@Param("id") Long id);


    // Consulta os agendamentos de um contratante
    List<Agendamento> findByIdContratante_Id(
            Long idContratante
    );


}

