
package com.scorpionTCC.demo.controller;

import com.scorpionTCC.demo.entity.SolicitacaoReagendamento;
import com.scorpionTCC.demo.service.SolicitacaoReagendamentoService;
import com.scorpionTCC.demo.repository.SolicitacaoReagendamentoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/reagendamentos")
@CrossOrigin(origins = "http://localhost:5173")
public class SolicitacaoReagendamentoController {

    private final SolicitacaoReagendamentoService service;
    private final SolicitacaoReagendamentoRepository repository;

    public SolicitacaoReagendamentoController(
            SolicitacaoReagendamentoService service,
            SolicitacaoReagendamentoRepository repository
    ) {
        this.service = service;
        this.repository = repository;
    }

    public record SolicitarRequest(
            LocalDateTime novaDataHora
    ) {}

    // Prestador solicita nova data e horário
    @PostMapping("/agendamento/{idAgendamento}/prestador/{idPrestador}")
    public ResponseEntity<SolicitacaoReagendamento> solicitar(
            @PathVariable Long idAgendamento,
            @PathVariable Long idPrestador,
            @RequestBody SolicitarRequest dados
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                service.solicitar(
                        idAgendamento,
                        idPrestador,
                        dados.novaDataHora()
                )
        );
    }

    // Contratante aceita a nova data
    @PostMapping("/{idReagendamento}/aceitar/contratante/{idContratante}")
    public ResponseEntity<SolicitacaoReagendamento> aceitar(
            @PathVariable Long idReagendamento,
            @PathVariable Long idContratante
    ) {
        return ResponseEntity.ok(
                service.responder(idReagendamento, idContratante, true)
        );
    }

    // Contratante recusa a nova data
    @PostMapping("/{idReagendamento}/recusar/contratante/{idContratante}")
    public ResponseEntity<SolicitacaoReagendamento> recusar(
            @PathVariable Long idReagendamento,
            @PathVariable Long idContratante
    ) {
        return ResponseEntity.ok(
                service.responder(idReagendamento, idContratante, false)
        );
    }

    // Pedidos recebidos pelo contratante
    @GetMapping("/contratante/{idContratante}")
    public ResponseEntity<List<SolicitacaoReagendamento>> listarContratante(
            @PathVariable Long idContratante
    ) {
        return ResponseEntity.ok(
                repository.findByAgendamento_IdContratante_Id(idContratante)
        );
    }

    // Pedidos enviados pelo prestador
    @GetMapping("/prestador/{idPrestador}")
    public ResponseEntity<List<SolicitacaoReagendamento>> listarPrestador(
            @PathVariable Long idPrestador
    ) {
        return ResponseEntity.ok(
                repository.findByAgendamento_IdPrestadorDeServico_Id(idPrestador)
        );
    }
}
