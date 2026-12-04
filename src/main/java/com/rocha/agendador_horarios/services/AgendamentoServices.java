package com.rocha.agendador_horarios.services;

import com.rocha.agendador_horarios.infrastructure.entity.AgendamentoEntity;
import com.rocha.agendador_horarios.infrastructure.repository.AgendamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Objects;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor

public class AgendamentoServices {
    
    private final AgendamentoRepository agendamentoRepository;

    public AgendamentoEntity salvarAgendamento(AgendamentoEntity agendamentoEntity) {
        LocalDateTime horaAgendamento = agendamentoEntity.getDataHoraAgendamento();
        if (Objects.isNull(horaAgendamento)) {
            throw new IllegalArgumentException("A data e hora do agendamento são obrigatórias.");
        }

        LocalDateTime horaFim = horaAgendamento.plusHours(1);
        AgendamentoEntity agendados = agendamentoRepository.findByServicoAndDataHoraAgendamentoBetween(
                agendamentoEntity.getServico(), horaAgendamento, horaFim);

        if (Objects.nonNull(agendados)) {
            throw new RuntimeException("Já existe um agendamento para este serviço neste horário.");
        }
        return agendamentoRepository.save(agendamentoEntity);
    }

    public void deletarAgendamento(LocalDateTime dataHoraAgendamento, String cliente) {
        agendamentoRepository.deleteByDataHoraAgendamentoAndCliente(dataHoraAgendamento, cliente);

    }

    public AgendamentoEntity buscarAgendamentoDoDia(LocalDate data) {
        LocalDateTime primeiraHoraDoDia = data.atStartOfDay();
        LocalDateTime ultimaHoraDoDia = data.atTime(23, 59, 59).plusDays(1).minusSeconds(1);
        return agendamentoRepository.findByDataHoraAgendamentoBetween(primeiraHoraDoDia, ultimaHoraDoDia);
    }

    public AgendamentoEntity alterarAgendamento(AgendamentoEntity agendamentoEntity,String cliente, LocalDateTime dataHoraAgendamento) {
        AgendamentoEntity agenda = agendamentoRepository.findByDataHoraAgendamentoAndCliente(dataHoraAgendamento, cliente);
        if (Objects.isNull(agenda)) {
            throw new RuntimeException("Agendamento não encontrado para o cliente e horário especificados.");
        }
        agendamentoEntity.setId(agenda.getId());
        return agendamentoRepository.save(agendamentoEntity);
    }
}