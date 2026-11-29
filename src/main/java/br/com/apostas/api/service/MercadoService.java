package br.com.apostas.api.service;

import br.com.apostas.api.exception.RegistroNaoEncontradoException;
import br.com.apostas.api.model.EventoEsportivo;
import br.com.apostas.api.model.Mercado;
import br.com.apostas.api.repository.MercadoRepository;
import br.com.apostas.api.repository.OpcaoApostaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Camada de serviço responsável pelos mercados de aposta vinculados aos eventos.
 */
@Service
@RequiredArgsConstructor
public class MercadoService {

    private final MercadoRepository mercadoRepository;
    private final OpcaoApostaRepository opcaoRepository;
    private final EventoEsportivoService eventoService;
    private final SequenciaService sequenciaService;

    public List<Mercado> listarTodos() {
        return mercadoRepository.findAll();
    }

    public List<Mercado> listarPorEvento(Integer codevento) {
        return mercadoRepository.findByEventoCodevento(codevento);
    }

    public Mercado buscarPorId(Integer id) {
        return mercadoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Mercado com ID " + id + " nao encontrado."));
    }

    public Mercado criar(Mercado mercado) {
        EventoEsportivo evento = eventoService.buscarPorId(mercado.getEvento().getCodevento());
        mercado.setEvento(evento);
        mercado.setStatus("ABERTO");
        mercado.setCodmercado(sequenciaService.proximoId("mercado"));
        return mercadoRepository.save(mercado);
    }

    public Mercado atualizar(Integer id, Mercado dadosNovos) {
        Mercado existente = buscarPorId(id);
        EventoEsportivo evento = eventoService.buscarPorId(dadosNovos.getEvento().getCodevento());

        if (dadosNovos.getTipo() != null) {
            existente.setTipo(dadosNovos.getTipo().trim());
        }
        if (dadosNovos.getStatus() != null && !dadosNovos.getStatus().isBlank()) {
            existente.setStatus(dadosNovos.getStatus().toUpperCase().trim());
        }
        existente.setEvento(evento);

        return mercadoRepository.save(existente);
    }

    public void deletar(Integer id) {
        Mercado mercado = buscarPorId(id);
        // O MongoDB não possui chaves estrangeiras: a integridade referencial é garantida pela aplicação
        if (opcaoRepository.existsByMercadoCodmercado(id)) {
            throw new IllegalStateException("Nao e possivel excluir o mercado '" + mercado.getTipo() + "' pois existem opcoes de aposta vinculadas a ele.");
        }
        mercadoRepository.delete(mercado);
    }
}
