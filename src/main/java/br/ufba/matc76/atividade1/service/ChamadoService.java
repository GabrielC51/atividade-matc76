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
        return new Chamado(
                dto.titulo(),
                dto.solicitante(),
                dto.setor(),
                dto.prioridade(),
                dto.status()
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
        Prioridade prioridadeEnum = Prioridade.valueOf(prioridade.toUpperCase());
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
        List<Object[]> resultados = repository.contarChamadosPorStatus();
        return resultados.stream().collect(Collectors.toMap(
                r -> ((Status) r[0]).name(),
                r -> (Long) r[1]
        ));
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
        chamadoExistente.setStatus(dto.status());

        return  toDTO(repository.save(chamadoExistente));
    }

    public void deletar(Long id){
        if(!repository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado");
        }
        repository.deleteById(id);
    }
}