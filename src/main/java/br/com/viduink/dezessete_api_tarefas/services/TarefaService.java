package br.com.viduink.dezessete_api_tarefas.services;

import br.com.viduink.dezessete_api_tarefas.dtos.TarefaRequest;
import br.com.viduink.dezessete_api_tarefas.dtos.TarefaResponse;
import br.com.viduink.dezessete_api_tarefas.entities.Tarefa;
import br.com.viduink.dezessete_api_tarefas.enums.Categoria;
import br.com.viduink.dezessete_api_tarefas.enums.Prioridade;
import br.com.viduink.dezessete_api_tarefas.repositories.TarefaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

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

        //Retornar os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método para atualizar uma tarefa existente
    public TarefaResponse alterar(UUID Id, TarefaRequest request) {

        //Procurando a tarefa no banco através do ID:
        var tarefa = tarefaRepository.findById(Id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para edição."));

        tarefa.setNome(request.nome());
        tarefa.setData(request.data());
        tarefa.setHora(request.hora());
        tarefa.setPrioridade(Prioridade.valueOf(request.prioridade()));
        tarefa.setCategoria(Categoria.valueOf(request.categoria()));
        tarefa.setUsuario(request.usuario());

        //Salvar a tarefa no banco de dados
        tarefaRepository.save(tarefa);

        //Retornar os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método para alterar o status de finalizado de uma tarefa existente
    public TarefaResponse finalizar(UUID Id, Boolean finalizada) {

        //Procurando a tarefa no banco através do ID:
        var tarefa = tarefaRepository.findById(Id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para edição."));

        tarefa.setFinalizada(finalizada);

        //Salvar a tarefa no banco de dados
        tarefaRepository.save(tarefa);

        //Retornar os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método para excluir uma tarefa existente
    public TarefaResponse excluir(UUID Id) {

        //Procurando a tarefa no banco através do ID:
        var tarefa = tarefaRepository.findById(Id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para edição."));

        //Excluir a tarefa no banco de dados
        tarefaRepository.delete(tarefa);

        //Retornar os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Metodo para consultar tarefas por período de datas e com paginação
    public Page<TarefaResponse> consultar(LocalDate dataInicio, LocalDate dataFim, int pagina, int tamanho) {

        if (tamanho > 25) {
            throw new IllegalArgumentException("A quantidade máxima de registros por página é de 25.");
        }

        if (dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("Período de datas inválido");
        }

        var paginacao = PageRequest.of(pagina, tamanho);

        var tarefas = tarefaRepository.findByDatas(dataInicio, dataFim, paginacao);

        return tarefas.map(this::toResponse);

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
