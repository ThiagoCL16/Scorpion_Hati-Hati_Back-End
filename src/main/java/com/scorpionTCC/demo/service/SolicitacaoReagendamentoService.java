
package com.scorpionTCC.demo.service;

import com.scorpionTCC.demo.entity.Agendamento;
import com.scorpionTCC.demo.entity.SolicitacaoReagendamento;
import com.scorpionTCC.demo.repository.AgendamentoRepository;
import com.scorpionTCC.demo.repository.SolicitacaoReagendamentoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class SolicitacaoReagendamentoService {

    private final SolicitacaoReagendamentoRepository
            reagendamentoRepository;

    private final AgendamentoRepository agendamentoRepository;

    public SolicitacaoReagendamentoService(
            SolicitacaoReagendamentoRepository reagendamentoRepository,
            AgendamentoRepository agendamentoRepository
    ) {
        this.reagendamentoRepository = reagendamentoRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional
    public SolicitacaoReagendamento solicitar(
            Long idAgendamento,
            Long idPrestador,
            LocalDateTime novaDataHora
    ) {

        if (novaDataHora == null ||
                !novaDataHora.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Escolha uma data e horário futuros"
            );
        }

        Agendamento agendamento = agendamentoRepository
                .findById(idAgendamento)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Agendamento não encontrado"
                ));

        if (agendamento.getIdPrestadorDeServico() == null ||
                !agendamento.getIdPrestadorDeServico()
                        .getId().equals(idPrestador)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Agendamento não pertence ao prestador"
            );
        }

        if (!"AGENDADO".equals(
                agendamento.getStatusAgendamento())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este agendamento não permite reagendamento"
            );
        }

        if (reagendamentoRepository
                .existsByAgendamento_IdAndStatusReagendamento(
                        idAgendamento, "PENDENTE")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um reagendamento pendente"
            );
        }

        SolicitacaoReagendamento pedido =
                new SolicitacaoReagendamento();

        pedido.setAgendamento(agendamento);
        pedido.setNovaDataHora(novaDataHora);
        pedido.setStatusReagendamento("PENDENTE");

        return reagendamentoRepository.save(pedido);
    }


    @Transactional
    public SolicitacaoReagendamento responder(
            Long idReagendamento,
            Long idContratante,
            boolean aceitar
    ) {
        SolicitacaoReagendamento pedido = reagendamentoRepository
                .findById(idReagendamento)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Solicitação de reagendamento não encontrada"
                ));

        Agendamento agendamento = agendamentoRepository
                .findById(pedido.getAgendamento().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Agendamento não encontrado"
                ));

        if (agendamento.getIdContratante() == null ||
                !agendamento.getIdContratante()
                        .getId().equals(idContratante)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Este agendamento não pertence ao contratante"
            );
        }

        if (!"PENDENTE".equals(pedido.getStatusReagendamento())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este reagendamento já foi respondido"
            );
        }

        if (!"AGENDADO".equals(agendamento.getStatusAgendamento())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este agendamento não pode ser reagendado"
            );
        }

        if (aceitar) {
            agendamento.setDataHoraAgendamento(
                    pedido.getNovaDataHora()
            );

            agendamentoRepository.save(agendamento);
            pedido.setStatusReagendamento("ACEITA");
        } else {
            pedido.setStatusReagendamento("RECUSADA");
        }

        return reagendamentoRepository.save(pedido);
    }

}
