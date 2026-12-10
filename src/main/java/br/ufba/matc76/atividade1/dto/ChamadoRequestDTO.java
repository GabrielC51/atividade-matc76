package br.ufba.matc76.atividade1.dto;

import br.ufba.matc76.atividade1.model.Prioridade;
import br.ufba.matc76.atividade1.model.Status;

public record ChamadoRequestDTO(
        String titulo,
        String solicitante,
        String setor,
        Prioridade prioridade,
        Status status
){}
