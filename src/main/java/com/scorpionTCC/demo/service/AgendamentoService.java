
package com.scorpionTCC.demo.service;

import com.scorpionTCC.demo.entity.Agendamento;
import com.scorpionTCC.demo.repository.AgendamentoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;

    public AgendamentoService(
            AgendamentoRepository agendamentoRepository
    ) {
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional
    public Agendamento cancelar(
            Long idAgendamento,
            Long idPrestador
    ) {
        Agendamento agendamento = agendamentoRepository
                .buscarParaAtualizar(idAgendamento)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Agendamento não encontrado"
                ));

        if (agendamento.getIdPrestadorDeServico() == null ||
                !agendamento.getIdPrestadorDeServico()
                        .getId().equals(idPrestador)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Este agendamento não pertence ao prestador"
            );
        }

        if (!"AGENDADO".equals(agendamento.getStatusAgendamento())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este agendamento não pode ser cancelado"
            );
        }

        agendamento.setStatusAgendamento("CANCELADO");

        return agendamentoRepository.save(agendamento);
    }
}
