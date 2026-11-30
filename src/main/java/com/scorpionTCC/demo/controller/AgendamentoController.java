
package com.scorpionTCC.demo.controller;

import com.scorpionTCC.demo.entity.Agendamento;
import com.scorpionTCC.demo.repository.AgendamentoRepository;

import org.springframework.web.bind.annotation.*;
import com.scorpionTCC.demo.service.AgendamentoService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoRepository agendamentoRepository;
    private final AgendamentoService agendamentoService;


    public AgendamentoController(
            AgendamentoRepository agendamentoRepository,
            AgendamentoService agendamentoService
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.agendamentoService = agendamentoService;
    }


    @GetMapping("/prestador/{idPrestador}")
    public List<AgendamentoResposta> listarPorPrestador(
            @PathVariable Long idPrestador
    ) {
        return agendamentoRepository
                .findByIdPrestadorDeServico_Id(idPrestador)
                .stream()
                .map(this::converter)
                .toList();
    }

    private AgendamentoResposta converter(Agendamento agendamento) {

        Long idVaga = agendamento.getIdVaga() != null
                ? agendamento.getIdVaga().getId()
                : null;


        String descricao;
        BigDecimal valor;
        String duracao;

        if (agendamento.getIdVaga() != null) {

            // Agendamento de vaga pública
            descricao = agendamento.getIdVaga()
                    .getDescricaoServicoVaga();

            valor = agendamento.getIdVaga().getValor();

            duracao = agendamento.getIdVaga().getDuracao();

        } else if (agendamento.getIdSolicitacao() != null) {

            // Agendamento de vaga privada
            descricao = agendamento.getIdSolicitacao()
                    .getEspecificacaoSolicitacao();

            valor = agendamento.getIdSolicitacao().getValor();

            duracao = agendamento.getIdSolicitacao().getDuracao();

        } else {

            descricao = null;
            valor = null;
            duracao = null;
        }



        return new AgendamentoResposta(
                agendamento.getId(),
                agendamento.getDataHoraAgendamento(),
                agendamento.getLocalServico(),
                agendamento.getStatusAgendamento(),
                idVaga,
                descricao,
                valor,
                duracao,
                agendamento.getIdPrestadorDeServico() != null
                        ? agendamento.getIdPrestadorDeServico().getId()
                        : null
        );

    }


    public record AgendamentoResposta(
            Long id,
            LocalDateTime dataHora,
            String localServico,
            String status,
            Long idVaga,
            String descricao,
            BigDecimal valor,
            String duracao,
            Long idPrestador
    ) {}



    @PatchMapping("/{idAgendamento}/cancelar/prestador/{idPrestador}")
    public AgendamentoResposta cancelar(
            @PathVariable Long idAgendamento,
            @PathVariable Long idPrestador
    ) {
        Agendamento agendamento = agendamentoService.cancelar(
                idAgendamento,
                idPrestador
        );

        return converter(agendamento);
    }


    @GetMapping("/contratante/{idContratante}")
    public List<AgendamentoResposta> listarPorContratante(
            @PathVariable Long idContratante
    ) {
        return agendamentoRepository
                .findByIdContratante_Id(idContratante)
                .stream()
                .map(this::converter)
                .toList();
    }


}
