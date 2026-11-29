package br.com.apostas.api.service;

import br.com.apostas.api.exception.RegistroNaoEncontradoException;
import br.com.apostas.api.model.Competicao;
import br.com.apostas.api.model.Esporte;
import br.com.apostas.api.repository.CompeticaoRepository;
import br.com.apostas.api.repository.EventoEsportivoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Camada de serviço responsável pelas regras de negócio de competições esportivas.
 */
@Service
@RequiredArgsConstructor
public class CompeticaoService {

    private final CompeticaoRepository competicaoRepository;
    private final EventoEsportivoRepository eventoRepository;
    private final EsporteService esporteService;
    private final SequenciaService sequenciaService;

    public List<Competicao> listarTodas() {
        return competicaoRepository.findAll();
    }

    public Competicao buscarPorId(Integer id) {
        return competicaoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Competicao com ID " + id + " nao encontrada."));
    }

    public Competicao criar(Competicao competicao) {
        validarDatas(competicao);
        Esporte esporte = esporteService.buscarPorId(competicao.getEsporte().getCodesporte());
        competicao.setEsporte(esporte);
        competicao.setCodcompeticao(sequenciaService.proximoId("competicao"));
        return competicaoRepository.save(competicao);
    }

    public Competicao atualizar(Integer id, Competicao dadosNovos) {
        Competicao existente = buscarPorId(id);
        validarDatas(dadosNovos);

        Esporte esporte = esporteService.buscarPorId(dadosNovos.getEsporte().getCodesporte());

        existente.setNome(dadosNovos.getNome());
        existente.setPais(dadosNovos.getPais());
        existente.setDataInicio(dadosNovos.getDataInicio());
        existente.setDataFim(dadosNovos.getDataFim());
        existente.setEsporte(esporte);

        return competicaoRepository.save(existente);
    }

    public void deletar(Integer id) {
        Competicao competicao = buscarPorId(id);
        // O MongoDB não possui chaves estrangeiras: a integridade referencial é garantida pela aplicação
        if (eventoRepository.existsByCompeticaoCodcompeticao(id)) {
            throw new IllegalStateException("Nao e possivel excluir a competicao '" + competicao.getNome() + "' pois existem eventos vinculados a ela.");
        }
        competicaoRepository.delete(competicao);
    }

    private void validarDatas(Competicao c) {
        if (c.getDataFim() != null && c.getDataFim().isBefore(c.getDataInicio())) {
            throw new IllegalArgumentException("A data de termino (" + c.getDataFim() + ") nao pode ser anterior a data de inicio (" + c.getDataInicio() + ").");
        }
    }
}
