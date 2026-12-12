package br.ufba.matc76.atividade1.service;

import br.ufba.matc76.atividade1.dto.ChamadoRequestDTO;
import br.ufba.matc76.atividade1.dto.ChamadoResponseDTO;
import br.ufba.matc76.atividade1.model.Chamado;
import br.ufba.matc76.atividade1.model.Prioridade;
import br.ufba.matc76.atividade1.model.Status;
import br.ufba.matc76.atividade1.repository.ChamadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChamadoService {

    @Autowired
    private ChamadoRepository repository;

    private ChamadoResponseDTO toDTO(Chamado chamado){
        return new ChamadoResponseDTO(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getSolicitante(), chamado.getSetor(),
                chamado.getPrioridade(),
                chamado.getStatus()
        );
    }

    private Chamado toEntity(ChamadoRequestDTO dto){
        // Como no Trabalho 01: se o status não for informado, o chamado nasce ABERTO
        Status status = dto.status() != null ? dto.status() : Status.ABERTO;
        return new Chamado(
                dto.titulo(),
                dto.solicitante(),
                dto.setor(),
                dto.prioridade(),
                status
        );
    }

    public List<ChamadoResponseDTO> listarTodos(){
        return repository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ChamadoResponseDTO buscaPorId(Long id){
        Chamado chamado = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Chamado não encontrado"
                ));
        return toDTO(chamado);
    }

    public List<ChamadoResponseDTO> buscarPorSetor(String setor){
        return repository.findBySetorIgnoreCase(setor).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ChamadoResponseDTO> buscarPorPrioridade(String prioridade){
        Prioridade prioridadeEnum;
        try {
            prioridadeEnum = Prioridade.valueOf(prioridade.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Prioridade inválida. Use: BAIXA, MEDIA ou ALTA"
            );
        }
        return repository.findByPrioridade(prioridadeEnum).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ChamadoResponseDTO> buscarPorTitulo(String texto){
        return repository.findByTituloContainingIgnoreCase(texto).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ChamadoResponseDTO> listarCriticos(){
        Prioridade  prioridadeEnum = Prioridade.valueOf("ALTA");
        Status statusEnum = Status.valueOf("RESOLVIDO");

        return repository.findByPrioridadeAndStatusNot(prioridadeEnum, statusEnum)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Map<String, Long> gerarResumo(){
        Map<Status, Long> contagem = new EnumMap<>(Status.class);
        for (Object[] r : repository.contarChamadosPorStatus()) {
            contagem.put((Status) r[0], (Long) r[1]);
        }

        long abertos = contagem.getOrDefault(Status.ABERTO, 0L);
        long emAndamento = contagem.getOrDefault(Status.EM_ANDAMENTO, 0L);
        long resolvidos = contagem.getOrDefault(Status.RESOLVIDO, 0L);

        Map<String, Long> resumo = new LinkedHashMap<>();
        resumo.put("abertos", abertos);
        resumo.put("emAndamento", emAndamento);
        resumo.put("resolvidos", resolvidos);
        resumo.put("total", abertos + emAndamento + resolvidos);
        return resumo;
    }

    public ChamadoResponseDTO criar(ChamadoRequestDTO dto){
        Chamado chamado = toEntity(dto);
        Chamado salvo = repository.save(chamado);
        return toDTO(salvo);
    }

    public ChamadoResponseDTO atualizar(Long id, ChamadoRequestDTO dto){
        Chamado chamadoExistente = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado"));

        chamadoExistente.setTitulo(dto.titulo());
        chamadoExistente.setSolicitante(dto.solicitante());
        chamadoExistente.setPrioridade(dto.prioridade());
        chamadoExistente.setSetor(dto.setor());
        if (dto.status() != null) {
            chamadoExistente.setStatus(dto.status());
        }

        return  toDTO(repository.save(chamadoExistente));
    }

    public void deletar(Long id){
        if(!repository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado");
        }
        repository.deleteById(id);
    }
}
