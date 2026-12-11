package br.ufba.matc76.atividade1.config;

import br.ufba.matc76.atividade1.model.Chamado;
import br.ufba.matc76.atividade1.model.Status;
import br.ufba.matc76.atividade1.model.Prioridade;
import br.ufba.matc76.atividade1.repository.ChamadoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private ChamadoRepository repository;

    @Override
    public void run(String... args) throws Exception{

        if (repository.count() == 0){
            repository.save(new Chamado(
                    "Impressora quebrada",
                    "João",
                    "financeiro",
                    Prioridade.ALTA,
                    Status.ABERTO)
            );

            repository.save(new Chamado(
                    "Computador não liga",
                    "Maria",
                    "RH",
                    Prioridade.ALTA,
                    Status.ABERTO)
            );

            repository.save(new Chamado(
                    "Troca de teclado",
                    "Pedro",
                    "TI",
                    Prioridade.BAIXA,
                    Status.RESOLVIDO)
            );

            repository.save(new Chamado(
                    "Sistema lento",
                    "Ana",
                    "Vendas",
                    Prioridade.MEDIA,
                    Status.EM_ANDAMENTO)
            );

            repository.save(new Chamado(
                    "Sem acesso à internet",
                    "Lucas",
                    "TI",
                    Prioridade.ALTA,
                    Status.ABERTO)
            );

            repository.save(new Chamado(
                    "Atualização de software",
                    "Carla",
                    "financeiro",
                    Prioridade.BAIXA,
                    Status.EM_ANDAMENTO)
            );

            repository.save(new Chamado(
                    "Impressora atolando papel",
                    "Rafael",
                    "RH",
                    Prioridade.MEDIA,
                    Status.ABERTO)
            );

            repository.save(new Chamado(
                    "Monitor piscando",
                    "Bianca",
                    "Vendas",
                    Prioridade.ALTA,
                    Status.RESOLVIDO)
            );

            repository.save(new Chamado(
                    "Email não sincroniza",
                    "Thiago",
                    "TI",
                    Prioridade.MEDIA,
                    Status.ABERTO)
            );

            repository.save(new Chamado(
                    "Solicitação de novo mouse",
                    "Julia",
                    "financeiro",
                    Prioridade.BAIXA,
                    Status.RESOLVIDO)
            );

            System.out.println("10 chamados fictícios cadastrados com sucesso para demonstração!");
            return;
        }
        System.out.println("Banco já existente!");
    }
}