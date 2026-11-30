
package com.scorpionTCC.demo.controller;

import com.scorpionTCC.demo.entity.VagaPrivada;
import com.scorpionTCC.demo.service.VagaPrivadaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/vagas-privadas")
@CrossOrigin(origins = "http://localhost:5173")
public class VagaPrivadaController {

    private final VagaPrivadaService vagaPrivadaService;

    public VagaPrivadaController(
            VagaPrivadaService vagaPrivadaService
    ) {
        this.vagaPrivadaService = vagaPrivadaService;
    }


    public record CriarPropostaRequest(
            String descricao,
            LocalDateTime dataHora,
            String duracao,
            BigDecimal valor,
            String localServico
    ) {}

    // Contratante envia proposta privada ao prestador
    @PostMapping("/contratante/{idContratante}/prestador/{idPrestador}")
    public ResponseEntity<VagaPrivada> criar(
            @PathVariable Long idContratante,
            @PathVariable Long idPrestador,
            @RequestBody CriarPropostaRequest dados
    ) {

        VagaPrivada proposta = vagaPrivadaService.criar(
                idContratante,
                idPrestador,
                dados.descricao(),
                dados.dataHora(),
                dados.duracao(),
                dados.valor(),
                dados.localServico()
        );


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(proposta);
    }

    // Prestador consulta propostas recebidas
    @GetMapping("/prestador/{idPrestador}")
    public ResponseEntity<List<VagaPrivada>> listarPorPrestador(
            @PathVariable Long idPrestador
    ) {
        return ResponseEntity.ok(
                vagaPrivadaService.listarPorPrestador(idPrestador)
        );
    }

    // Contratante consulta propostas enviadas
    @GetMapping("/contratante/{idContratante}")
    public ResponseEntity<List<VagaPrivada>> listarPorContratante(
            @PathVariable Long idContratante
    ) {
        return ResponseEntity.ok(
                vagaPrivadaService.listarPorContratante(idContratante)
        );
    }

    // Prestador aceita uma proposta privada
    @PostMapping("/{idProposta}/aceitar/prestador/{idPrestador}")
    public ResponseEntity<VagaPrivada> aceitar(
            @PathVariable Long idProposta,
            @PathVariable Long idPrestador
    ) {
        return ResponseEntity.ok(
                vagaPrivadaService.aceitar(idProposta, idPrestador)
        );
    }

    // Prestador recusa uma proposta privada
    @PostMapping("/{idProposta}/recusar/prestador/{idPrestador}")
    public ResponseEntity<VagaPrivada> recusar(
            @PathVariable Long idProposta,
            @PathVariable Long idPrestador
    ) {
        return ResponseEntity.ok(
                vagaPrivadaService.recusar(idProposta, idPrestador)
        );
    }

}
