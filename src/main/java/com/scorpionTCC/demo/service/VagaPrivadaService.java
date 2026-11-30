
package com.scorpionTCC.demo.service;

import com.scorpionTCC.demo.entity.Contratante;
import com.scorpionTCC.demo.entity.PrestadorServico;
import com.scorpionTCC.demo.entity.VagaPrivada;

import com.scorpionTCC.demo.repository.ContratanteRepository;
import com.scorpionTCC.demo.repository.PrestadorRepository;
import com.scorpionTCC.demo.repository.VagaPrivadaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import com.scorpionTCC.demo.entity.Agendamento;
import com.scorpionTCC.demo.repository.AgendamentoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VagaPrivadaService {

    private final VagaPrivadaRepository vagaPrivadaRepository;
    private final ContratanteRepository contratanteRepository;
    private final PrestadorRepository prestadorRepository;
    private final AgendamentoRepository agendamentoRepository;


    public VagaPrivadaService(
            VagaPrivadaRepository vagaPrivadaRepository,
            ContratanteRepository contratanteRepository,
            PrestadorRepository prestadorRepository,
            AgendamentoRepository agendamentoRepository
    ) {
        this.vagaPrivadaRepository = vagaPrivadaRepository;
        this.contratanteRepository = contratanteRepository;
        this.prestadorRepository = prestadorRepository;
        this.agendamentoRepository = agendamentoRepository;
    }


    @Transactional
    public VagaPrivada criar(
            Long idContratante,
            Long idPrestador,
            String descricao,
            LocalDateTime dataHora,
            String duracao,
            BigDecimal valor,
            String localServico
    ) {
        if (descricao == null || descricao.isBlank()
                || descricao.length() > 255
                || dataHora == null
                || duracao == null || duracao.isBlank()
                || duracao.length() > 50
                || valor == null || valor.signum() <= 0
                || valor.scale() > 2
                || localServico == null || localServico.isBlank()
                || localServico.length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Confira os dados da proposta privada"
            );
        }

        Contratante contratante = contratanteRepository
                .findById(idContratante)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Contratante não encontrado"
                ));

        PrestadorServico prestador = prestadorRepository
                .findById(idPrestador)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prestador não encontrado"
                ));

        VagaPrivada proposta = new VagaPrivada();

        proposta.setIdContratante(contratante);
        proposta.setIdPrestadorDeServico(prestador);
        proposta.setEspecificacaoSolicitacao(descricao);
        proposta.setDataHora(dataHora);
        proposta.setDuracao(duracao);
        proposta.setValor(valor);
        proposta.setLocalServico(localServico);
        proposta.setStatusSolicitacao("PENDENTE");

        return vagaPrivadaRepository.save(proposta);
    }


    // Prestador consulta propostas recebidas
    @Transactional(readOnly = true)
    public List<VagaPrivada> listarPorPrestador(Long idPrestador) {
        return vagaPrivadaRepository
                .findByIdPrestadorDeServico_Id(idPrestador);
    }

    // Contratante consulta propostas enviadas
    @Transactional(readOnly = true)
    public List<VagaPrivada> listarPorContratante(Long idContratante) {
        return vagaPrivadaRepository
                .findByIdContratante_Id(idContratante);
    }

    @Transactional
    public VagaPrivada aceitar(Long idProposta, Long idPrestador) {

        VagaPrivada proposta = vagaPrivadaRepository
                .buscarParaAtualizar(idProposta)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Proposta privada não encontrada"
                ));

        if (!proposta.getIdPrestadorDeServico().getId()
                .equals(idPrestador)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Esta proposta não pertence ao prestador"
            );
        }

        if (!"PENDENTE".equals(proposta.getStatusSolicitacao())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta proposta já foi respondida"
            );
        }

        if (agendamentoRepository.existsByIdSolicitacao_Id(idProposta)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta proposta já possui um agendamento"
            );
        }

        Agendamento agendamento = new Agendamento();
        agendamento.setIdContratante(proposta.getIdContratante());
        agendamento.setIdPrestadorDeServico(
                proposta.getIdPrestadorDeServico()
        );
        agendamento.setIdSolicitacao(proposta);
        agendamento.setDataHoraAgendamento(proposta.getDataHora());
        agendamento.setLocalServico(proposta.getLocalServico());
        agendamento.setStatusAgendamento("AGENDADO");

        agendamentoRepository.save(agendamento);

        proposta.setStatusSolicitacao("ACEITA");

        return vagaPrivadaRepository.save(proposta);
    }

    @Transactional
    public VagaPrivada recusar(Long idProposta, Long idPrestador) {

        VagaPrivada proposta = vagaPrivadaRepository
                .buscarParaAtualizar(idProposta)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Proposta privada não encontrada"
                ));

        if (!proposta.getIdPrestadorDeServico().getId()
                .equals(idPrestador)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Esta proposta não pertence ao prestador"
            );
        }

        if (!"PENDENTE".equals(proposta.getStatusSolicitacao())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta proposta já foi respondida"
            );
        }

        proposta.setStatusSolicitacao("RECUSADA");

        return vagaPrivadaRepository.save(proposta);
    }

}
