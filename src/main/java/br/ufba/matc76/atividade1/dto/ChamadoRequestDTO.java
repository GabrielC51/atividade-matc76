package br.ufba.matc76.atividade1.dto;

import br.ufba.matc76.atividade1.model.Prioridade;
import br.ufba.matc76.atividade1.model.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// status é opcional: no cadastro o padrão é ABERTO e na atualização o atual é mantido
public record ChamadoRequestDTO(
        @NotBlank String titulo,
        @NotBlank String solicitante,
        @NotBlank String setor,
        @NotNull Prioridade prioridade,
        Status status
){}
