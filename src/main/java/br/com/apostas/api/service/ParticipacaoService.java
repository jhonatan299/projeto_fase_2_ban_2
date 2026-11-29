package br.com.apostas.api.service;

import br.com.apostas.api.dto.ParticipacaoRequestDTO;
import br.com.apostas.api.exception.RegistroNaoEncontradoException;
import br.com.apostas.api.model.Competidor;
import br.com.apostas.api.model.EventoEsportivo;
import br.com.apostas.api.model.Participacao;
import br.com.apostas.api.repository.EventoEsportivoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Camada de serviço responsável pela gestão de participações de competidores em partidas.
 * As participações ficam embutidas no array 'competidores' de cada documento de 'evento_esportivo'.
 */
@Service
@RequiredArgsConstructor
public class ParticipacaoService {

    private final EventoEsportivoRepository eventoRepository;
    private final EventoEsportivoService eventoService;
    private final CompetidorService competidorService;

    public List<Participacao> listarTodas() {
        return eventoRepository.findAll().stream()
                .flatMap(evento -> paraParticipacoes(evento).stream())
                .toList();
    }

    public List<Participacao> listarPorEvento(Integer codevento) {
        return eventoRepository.findById(codevento)
                .map(this::paraParticipacoes)
                .orElse(List.of());
    }

    public List<Participacao> listarPorCompetidor(Integer codcompetidor) {
        return eventoRepository.findByCompetidor(codcompetidor).stream()
                .flatMap(evento -> paraParticipacoes(evento).stream())
                .filter(p -> p.getCompetidor().getCodcompetidor().equals(codcompetidor))
                .toList();
    }

    public Participacao registrarParticipacao(ParticipacaoRequestDTO dto) {
        EventoEsportivo evento = eventoService.buscarPorId(dto.getCodevento());
        Competidor competidor = competidorService.buscarPorId(dto.getCodcompetidor());

        if (contemCompetidor(evento, dto.getCodcompetidor())) {
            throw new IllegalArgumentException("O competidor '" + competidor.getNome() + "' ja esta registrado neste evento.");
        }

        br.com.apostas.api.model.Esporte esporte = (evento.getCompeticao() != null) ? evento.getCompeticao().getEsporte() : null;
        int max = (esporte != null && esporte.getMaxCompetidoresEvento() != null)
                ? esporte.getMaxCompetidoresEvento()
                : 2;

        int contagemAtual = evento.getCompetidores().size();
        if (contagemAtual >= max) {
            String nomeEsporte = (esporte != null) ? esporte.getNome() : "Desconhecido";
            throw new IllegalArgumentException("Este evento ja atingiu o limite de " + max + " competidores para o esporte '" + nomeEsporte + "'.");
        }

        // Adiciona o _id do competidor ao array embutido do evento
        evento.getCompetidores().add(competidor);
        eventoRepository.save(evento);

        return Participacao.builder()
                .evento(evento)
                .competidor(competidor)
                .build();
    }

    public void removerParticipacao(Integer codevento, Integer codcompetidor) {
        EventoEsportivo evento = eventoService.buscarPorId(codevento);
        if (!contemCompetidor(evento, codcompetidor)) {
            throw new RegistroNaoEncontradoException("Participacao nao encontrada.");
        }
        evento.getCompetidores().removeIf(c -> c.getCodcompetidor().equals(codcompetidor));
        eventoRepository.save(evento);
    }

    private boolean contemCompetidor(EventoEsportivo evento, Integer codcompetidor) {
        return evento.getCompetidores().stream()
                .anyMatch(c -> c.getCodcompetidor().equals(codcompetidor));
    }

    private List<Participacao> paraParticipacoes(EventoEsportivo evento) {
        return evento.getCompetidores().stream()
                .map(c -> Participacao.builder().evento(evento).competidor(c).build())
                .toList();
    }
}
