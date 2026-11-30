
package com.scorpionTCC.demo.repository;

import com.scorpionTCC.demo.entity.VagaPrivada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;

@Repository
public interface VagaPrivadaRepository
        extends JpaRepository<VagaPrivada, Long> {

    // Propostas recebidas pelo prestador
    List<VagaPrivada> findByIdPrestadorDeServico_Id(
            Long idPrestador
    );

    // Propostas enviadas pelo contratante
    List<VagaPrivada> findByIdContratante_Id(
            Long idContratante
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM VagaPrivada v WHERE v.id = :id")
    Optional<VagaPrivada> buscarParaAtualizar(@Param("id") Long id);

}
