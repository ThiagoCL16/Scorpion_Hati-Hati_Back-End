package com.scorpionTCC.demo.repository;

import com.scorpionTCC.demo.entity.VagaPublica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VagaRepository extends JpaRepository<VagaPublica, Long> {
    @Query("SELECT vp from VagaPublica vp WHERE idContratante.id = ?1")
    List<VagaPublica> findByIdDoContratante(Long idContratante);
}
