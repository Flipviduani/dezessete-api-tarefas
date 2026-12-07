package br.com.viduink.dezessete_api_tarefas.services;

import br.com.viduink.dezessete_api_tarefas.dtos.TarefaRequest;
import br.com.viduink.dezessete_api_tarefas.dtos.TarefaResponse;
import br.com.viduink.dezessete_api_tarefas.entities.Tarefa;
import br.com.viduink.dezessete_api_tarefas.enums.Categoria;
import br.com.viduink.dezessete_api_tarefas.enums.Prioridade;
import br.com.viduink.dezessete_api_tarefas.repositories.TarefaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TarefaService {

    @Autowired
    private TarefaRepository tarefaRepository;

    //Método para inserir uma nova tarefa
    public TarefaResponse inserir(TarefaRequest request) {

        //Criando um objeto da classe de entidade
        var tarefa = new Tarefa();

        tarefa.setNome(request.nome());
        tarefa.setData(request.data());
        tarefa.setHora(request.hora());
        tarefa.setPrioridade(Prioridade.valueOf(request.prioridade()));
        tarefa.setCategoria(Categoria.valueOf(request.categoria()));
        tarefa.setUsuario(request.usuario());
        tarefa.setFinalizada(false);

        //Salvar a tarefa no banco de dados
        tarefaRepository.save(tarefa);

        //Retoornar os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método privado auxiliar para copiar os dados da entidade
    //Tarefa para um objeto do RECORD TarefaResponse
    private TarefaResponse toResponse(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getNome(),
                tarefa.getData(),
                tarefa.getHora(),
                tarefa.getPrioridade().toString(),
                tarefa.getCategoria().toString(),
                tarefa.getUsuario(),
                tarefa.isFinalizada()
        );
    }
}
