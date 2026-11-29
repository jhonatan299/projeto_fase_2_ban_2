package br.com.apostas.api.service;

import br.com.apostas.api.exception.RegistroNaoEncontradoException;
import br.com.apostas.api.model.Mercado;
import br.com.apostas.api.model.OpcaoAposta;
import br.com.apostas.api.repository.ApostaRepository;
import br.com.apostas.api.repository.OpcaoApostaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Camada de serviço responsável pelas opções de palpites e cotações (odds).
 */
@Service
@RequiredArgsConstructor
public class OpcaoApostaService {

    private final OpcaoApostaRepository opcaoRepository;
    private final ApostaRepository apostaRepository;
    private final MercadoService mercadoService;
    private final SequenciaService sequenciaService;

    public List<OpcaoAposta> listarTodas() {
        return opcaoRepository.findAll();
    }

    public List<OpcaoAposta> listarPorMercado(Integer codmercado) {
        return opcaoRepository.findByMercadoCodmercado(codmercado);
    }

    public OpcaoAposta buscarPorId(Integer id) {
        return opcaoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Opcao de Aposta com ID " + id + " nao encontrada."));
    }

    public OpcaoAposta criar(OpcaoAposta opcao) {
        if (opcao.getOdd().compareTo(BigDecimal.ONE) <= 0) {
            throw new IllegalArgumentException("A odd deve ser estritamente superior a 1.00.");
        }
        Mercado mercado = mercadoService.buscarPorId(opcao.getMercado().getCodmercado());
        opcao.setMercado(mercado);
        opcao.setCodopcao(sequenciaService.proximoId("opcao_aposta"));
        return opcaoRepository.save(opcao);
    }

    public OpcaoAposta atualizar(Integer id, OpcaoAposta dadosNovos) {
        OpcaoAposta existente = buscarPorId(id);
        if (dadosNovos.getOdd().compareTo(BigDecimal.ONE) <= 0) {
            throw new IllegalArgumentException("A odd deve ser estritamente superior a 1.00.");
        }

        Mercado mercado = mercadoService.buscarPorId(dadosNovos.getMercado().getCodmercado());

        existente.setResultado(dadosNovos.getResultado());
        existente.setOdd(dadosNovos.getOdd());
        existente.setDescricao(dadosNovos.getDescricao());
        existente.setMercado(mercado);

        return opcaoRepository.save(existente);
    }

    public void deletar(Integer id) {
        OpcaoAposta opcao = buscarPorId(id);
        // O MongoDB não possui chaves estrangeiras: a integridade referencial é garantida pela aplicação
        if (apostaRepository.existsByItemOpcao(id)) {
            throw new IllegalStateException("Nao e possivel excluir a opcao '" + opcao.getResultado() + "' pois existem apostas que a utilizam.");
        }
        opcaoRepository.delete(opcao);
    }
}
