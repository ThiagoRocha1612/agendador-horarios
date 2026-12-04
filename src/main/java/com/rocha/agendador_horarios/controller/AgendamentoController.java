package com.rocha.agendador_horarios.controller;

import com.rocha.agendador_horarios.infrastructure.entity.AgendamentoEntity;
import com.rocha.agendador_horarios.services.AgendamentoServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/agendamento")
@RequiredArgsConstructor

public class AgendamentoController {
    private final AgendamentoServices agendamentoServices;

    @PostMapping
    public ResponseEntity<AgendamentoEntity> salvarAgendamento(@RequestBody AgendamentoEntity agendamentoEntity) {
        AgendamentoEntity agendamentoSalvo = agendamentoServices.salvarAgendamento(agendamentoEntity);
        return ResponseEntity.accepted().body(agendamentoSalvo);
    }

    @DeleteMapping
    public ResponseEntity<Void> excluirAgendamento(@RequestParam String cliente, @RequestParam LocalDateTime dataHoraAgendamento) {
        agendamentoServices.deletarAgendamento(dataHoraAgendamento, cliente);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<AgendamentoEntity>buscarAgendamentoDoDia(@RequestParam LocalDateTime dataHoraAgendamento) {
        AgendamentoEntity agendamentoDoDia = agendamentoServices.buscarAgendamentoDoDia(dataHoraAgendamento.toLocalDate());
        return ResponseEntity.ok().body(agendamentoDoDia);
    }

    @PutMapping
    public ResponseEntity<AgendamentoEntity> alterarAgendamento(@RequestParam String cliente,
                                                                @RequestParam LocalDateTime dataHoraAgendamento,
                                                                @RequestParam AgendamentoEntity agendamentoEntity) {
        agendamentoServices.deletarAgendamento(dataHoraAgendamento, cliente);
        return ResponseEntity.accepted().body(agendamentoServices.alterarAgendamento(agendamentoEntity,cliente,dataHoraAgendamento));
    }
}