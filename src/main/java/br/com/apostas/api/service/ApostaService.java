package br.com.apostas.api.service;

import br.com.apostas.api.dto.ApostaRequestDTO;
import br.com.apostas.api.dto.LiquidarApostaDTO;
import br.com.apostas.api.exception.RegistroNaoEncontradoException;
import br.com.apostas.api.model.Aposta;
import br.com.apostas.api.model.ItemAposta;
import br.com.apostas.api.model.OpcaoAposta;
import br.com.apostas.api.model.Usuario;
import br.com.apostas.api.repository.ApostaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Camada de serviço responsável pelas regras de negócio de apostas.
 * Os itens ficam embutidos no documento da aposta, então cada gravação do bilhete é atômica.
 */
@Service
@RequiredArgsConstructor
public class ApostaService {

    private final ApostaRepository apostaRepository;
    private final UsuarioService usuarioService;
    private final OpcaoApostaService opcaoService;
    private final SequenciaService sequenciaService;

    public List<Aposta> listarTodas() {
        return apostaRepository.findAll();
    }

    public Aposta buscarPorId(Integer id) {
        return apostaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Aposta com ID " + id + " nao encontrada."));
    }

    public List<ItemAposta> buscarItensDaAposta(Integer codaposta) {
        return buscarPorId(codaposta).getItens();
    }

    // Valida apostador, congela odds e grava bilhete + itens em um único documento (operação atômica)
    public Aposta efetuarAposta(ApostaRequestDTO dto) {

        Usuario usuario = usuarioService.buscarPorId(dto.getCodusuario());
        if (!usuario.isAtivo()) {
            throw new IllegalArgumentException("Operacao bloqueada: O usuario '" + usuario.getNome() + "' nao esta ATIVO (Status atual: " + usuario.getStatus() + ").");
        }

        List<OpcaoAposta> opcoesSelecionadas = new ArrayList<>();

        for (Integer codOpcao : dto.getCodigosOpcoes()) {
            OpcaoAposta opcao = opcaoService.buscarPorId(codOpcao);
            if (!opcao.getMercado().isAberto()) {
                throw new IllegalArgumentException("A opcao '" + opcao.getResultado() + "' (ID " + codOpcao + ") nao pode ser selecionada: o mercado correspondente '" +
                        opcao.getMercado().getTipo() + "' nao esta ABERTO (Status atual: " + opcao.getMercado().getStatus() + ").");
            }
            opcoesSelecionadas.add(opcao);
        }

        List<ItemAposta> itens = new ArrayList<>();
        for (OpcaoAposta opcao : opcoesSelecionadas) {
            itens.add(ItemAposta.builder()
                    .coditem(sequenciaService.proximoId("item_aposta"))
                    .opcao(opcao)
                    .oddcadastrada(opcao.getOdd())
                    .resultado("PENDENTE")
                    .build());
        }

        Aposta novaAposta = Aposta.builder()
                .codaposta(sequenciaService.proximoId("aposta"))
                .usuario(usuario)
                .valor(dto.getValor())
                .status("PENDENTE")
                .dataHora(LocalDateTime.now())
                .itens(itens)
                .build();

        return apostaRepository.save(novaAposta);
    }

    // Processa a liquidação financeira da aposta (GANHA, PERDIDA ou CANCELADA)
    public Aposta liquidarAposta(Integer codaposta, LiquidarApostaDTO dto) {
        Aposta aposta = buscarPorId(codaposta);
        String novoStatus = dto.getStatus().toUpperCase();

        if ("GANHA".equals(novoStatus)) {
            BigDecimal oddTotal = BigDecimal.ONE;
            for (ItemAposta item : aposta.getItens()) {
                oddTotal = oddTotal.multiply(item.getOddcadastrada());
                item.setResultado("GANHA");
            }
            BigDecimal retorno = aposta.getValor().multiply(oddTotal).setScale(2, RoundingMode.HALF_UP);
            aposta.setValorRetorno(retorno);
            aposta.setStatus("GANHA");
        } else if ("PERDIDA".equals(novoStatus)) {
            aposta.getItens().forEach(item -> item.setResultado("PERDIDA"));
            aposta.setValorRetorno(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            aposta.setStatus("PERDIDA");
        } else if ("CANCELADA".equals(novoStatus)) {
            aposta.getItens().forEach(item -> item.setResultado("CANCELADA"));
            aposta.setValorRetorno(aposta.getValor());
            aposta.setStatus("CANCELADA");
        }

        // Status do bilhete e dos itens embutidos são atualizados em uma única gravação
        return apostaRepository.save(aposta);
    }

    public Aposta efetuarAposta(Integer codusuario, BigDecimal valor, List<Integer> codigosOpcoes) {
        ApostaRequestDTO dto = new ApostaRequestDTO();
        dto.setCodusuario(codusuario);
        dto.setValor(valor);
        dto.setCodigosOpcoes(codigosOpcoes);
        return efetuarAposta(dto);
    }

    public Aposta liquidarAposta(Integer codaposta, String status) {
        LiquidarApostaDTO dto = new LiquidarApostaDTO();
        dto.setStatus(status);
        return liquidarAposta(codaposta, dto);
    }

    public void deletar(Integer id) {
        Aposta aposta = buscarPorId(id);
        apostaRepository.delete(aposta);
    }
}
