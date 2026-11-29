package br.com.apostas.api.service;

import br.com.apostas.api.exception.RegistroNaoEncontradoException;
import br.com.apostas.api.model.Competidor;
import br.com.apostas.api.repository.CompetidorRepository;
import br.com.apostas.api.repository.EventoEsportivoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Camada de serviço responsável pelo cadastro e validações de competidores.
 */
@Service
@RequiredArgsConstructor
public class CompetidorService {

    private final CompetidorRepository competidorRepository;
    private final EventoEsportivoRepository eventoRepository;
    private final SequenciaService sequenciaService;

    public List<Competidor> listarTodos() {
        return competidorRepository.findAll();
    }

    public Competidor buscarPorId(Integer id) {
        return competidorRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Competidor com ID " + id + " nao encontrado."));
    }

    public Competidor criar(Competidor competidor) {

        competidor.setTipo(competidor.getTipo().toUpperCase());
        competidor.setCodcompetidor(sequenciaService.proximoId("competidor"));
        return competidorRepository.save(competidor);
    }

    public Competidor atualizar(Integer id, Competidor dadosNovos) {
        Competidor existente = buscarPorId(id);
        existente.setNome(dadosNovos.getNome());
        existente.setTipo(dadosNovos.getTipo().toUpperCase());
        return competidorRepository.save(existente);
    }

    public void deletar(Integer id) {
        Competidor competidor = buscarPorId(id);
        // O MongoDB não possui chaves estrangeiras: a integridade referencial é garantida pela aplicação
        if (eventoRepository.existsByCompetidor(id)) {
            throw new IllegalStateException("Nao e possivel excluir o competidor '" + competidor.getNome() + "' pois ele participa de eventos cadastrados.");
        }
        competidorRepository.delete(competidor);
    }
}
