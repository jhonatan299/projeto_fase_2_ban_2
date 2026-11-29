package br.com.apostas.api.service;

import br.com.apostas.api.exception.RegistroNaoEncontradoException;
import br.com.apostas.api.model.Competicao;
import br.com.apostas.api.model.EventoEsportivo;
import br.com.apostas.api.repository.EventoEsportivoRepository;
import br.com.apostas.api.repository.MercadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Camada de serviço responsável pelo controle de eventos esportivos e partidas.
 */
@Service
@RequiredArgsConstructor
public class EventoEsportivoService {

    private final EventoEsportivoRepository eventoRepository;
    private final MercadoRepository mercadoRepository;
    private final CompeticaoService competicaoService;
    private final SequenciaService sequenciaService;

    public List<EventoEsportivo> listarTodos() {
        return eventoRepository.findAll();
    }

    public EventoEsportivo buscarPorId(Integer id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Evento Esportivo com ID " + id + " nao encontrado."));
    }

    public EventoEsportivo criar(EventoEsportivo evento) {
        Competicao competicao = competicaoService.buscarPorId(evento.getCompeticao().getCodcompeticao());
        evento.setCompeticao(competicao);
        if (evento.getDescricao() != null) {
            evento.setDescricao(evento.getDescricao().trim());
        }
        evento.setStatus("AGENDADO");
        evento.setCodevento(sequenciaService.proximoId("evento_esportivo"));
        return eventoRepository.save(evento);
    }

    public EventoEsportivo atualizar(Integer id, EventoEsportivo dadosNovos) {
        EventoEsportivo existente = buscarPorId(id);
        Competicao competicao = competicaoService.buscarPorId(dadosNovos.getCompeticao().getCodcompeticao());

        if (dadosNovos.getDescricao() != null) {
            existente.setDescricao(dadosNovos.getDescricao().trim());
        }
        if (dadosNovos.getDataHora() != null) {
            existente.setDataHora(dadosNovos.getDataHora());
        }
        if (dadosNovos.getStatus() != null && !dadosNovos.getStatus().isBlank()) {
            existente.setStatus(dadosNovos.getStatus().toUpperCase().trim());
        }
        existente.setCompeticao(competicao);

        return eventoRepository.save(existente);
    }

    public void deletar(Integer id) {
        EventoEsportivo evento = buscarPorId(id);
        // O MongoDB não possui chaves estrangeiras: a integridade referencial é garantida pela aplicação
        if (mercadoRepository.existsByEventoCodevento(id)) {
            throw new IllegalStateException("Nao e possivel excluir o evento '" + evento.getDescricao() + "' pois existem mercados vinculados a ele.");
        }
        eventoRepository.delete(evento);
    }
}
