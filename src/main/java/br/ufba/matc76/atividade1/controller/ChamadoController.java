package br.ufba.matc76.atividade1.controller;

import br.ufba.matc76.atividade1.model.Chamado;
import br.ufba.matc76.atividade1.model.Prioridade;
import br.ufba.matc76.atividade1.model.Status;
import br.ufba.matc76.atividade1.dto.ChamadoRequestDTO;
import br.ufba.matc76.atividade1.dto.ChamadoResponseDTO;
import br.ufba.matc76.atividade1.service.ChamadoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    @Autowired
    private ChamadoService service;

    @GetMapping({"", "/"})
    public ResponseEntity<List<ChamadoResponseDTO>> listar(){
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> buscaPorId(@PathVariable Long id){
        return ResponseEntity.ok(service.buscaPorId(id));
    }

    @GetMapping("/setor")
    public ResponseEntity<List<ChamadoResponseDTO>> buscaPorSetor(@RequestParam String setor){
        return ResponseEntity.ok(service.buscarPorSetor(setor));
    }

    @GetMapping("/prioridade")
    public ResponseEntity<List<ChamadoResponseDTO>> buscaPorPrioridade(@RequestParam String prioridade){
        return ResponseEntity.ok(service.buscarPorPrioridade(prioridade));
    }

    @GetMapping("/busca")
    public ResponseEntity<List<ChamadoResponseDTO>> buscaPorTitulo(@RequestParam String texto){
        return ResponseEntity.ok(service.buscarPorTitulo(texto));
    }

    @GetMapping("/criticos")
    public ResponseEntity<List<ChamadoResponseDTO>> listarCriticos(){
        return ResponseEntity.ok(service.listarCriticos());
    }

    @GetMapping("/resumo")
    public ResponseEntity<Map<String, Long>> resumo(){
        return ResponseEntity.ok(service.gerarResumo());
    }

    @PostMapping
    public ResponseEntity<ChamadoResponseDTO> criar(@RequestBody ChamadoRequestDTO dto){
        ChamadoResponseDTO novoChamado = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoChamado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> atualizar(@PathVariable Long id, @RequestBody ChamadoRequestDTO dto){
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> deletar(@PathVariable Long id){
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}