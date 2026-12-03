package br.com.apostas.api.repository;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório para consultas analíticas via Aggregation Pipeline do MongoDB.
 * Os JOINs do SQL foram substituídos por estágios $lookup + $unwind e os GROUP BY por $group.
 */
@org.springframework.stereotype.Repository
@RequiredArgsConstructor
public class RelatorioRepository {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MongoTemplate mongoTemplate;

    // Relatório 1: Histórico completo e detalhado de apostas por usuário
    public List<Map<String, Object>> historicoApostasUsuario(int codusuario) {
        List<Document> pipeline = List.of(
                new Document("$match", new Document("usuario", codusuario)),
                new Document("$unwind", "$itens"),
                lookup("opcao_aposta", "itens.opcao", "opcao"),
                new Document("$unwind", "$opcao"),
                lookup("mercado", "opcao.mercado", "mercado"),
                new Document("$unwind", "$mercado"),
                lookup("evento_esportivo", "mercado.evento", "evento"),
                new Document("$unwind", "$evento"),
                lookup("competicao", "evento.competicao", "comp"),
                new Document("$unwind", "$comp"),
                lookup("esporte", "comp.esporte", "esp"),
                new Document("$unwind", "$esp"),
                new Document("$sort", new Document("dataHora", -1).append("_id", -1).append("itens.coditem", 1))
        );

        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Document d : agregar("aposta", pipeline)) {
            Document item = d.get("itens", Document.class);
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("codaposta", d.get("_id"));
            r.put("data_aposta", formatarData(d.getDate("dataHora")));
            r.put("valor_aposta", decimal(d.get("valor")));
            r.put("status_aposta", d.get("status"));
            r.put("valor_retorno", decimal(d.get("valorRetorno")));
            r.put("coditem", item.get("coditem"));
            r.put("oddcadastrada", decimal(item.get("oddcadastrada")));
            r.put("status_item", item.get("resultado"));
            r.put("palpite", d.get("opcao", Document.class).get("resultado"));
            r.put("tipo_mercado", d.get("mercado", Document.class).get("tipo"));
            r.put("data_evento", formatarData(d.get("evento", Document.class).getDate("dataHora")));
            r.put("nome_competicao", d.get("comp", Document.class).get("nome"));
            r.put("nome_esporte", d.get("esp", Document.class).get("nome"));
            linhas.add(r);
        }
        return linhas;
    }

    // Relatório 2: Volume financeiro total e ticket médio agrupado por competição
    public List<Map<String, Object>> volumeApostadoPorCompeticao() {
        List<Document> pipeline = List.of(
                new Document("$unwind", "$itens"),
                lookup("opcao_aposta", "itens.opcao", "opcao"),
                new Document("$unwind", "$opcao"),
                lookup("mercado", "opcao.mercado", "mercado"),
                new Document("$unwind", "$mercado"),
                lookup("evento_esportivo", "mercado.evento", "evento"),
                new Document("$unwind", "$evento"),
                // 1º agrupamento: uma linha por (competição, aposta), para que uma aposta com
                // vários itens na mesma competição não tenha o valor somado mais de uma vez
                new Document("$group", new Document("_id", new Document("competicao", "$evento.competicao").append("aposta", "$_id"))
                        .append("valor", new Document("$first", "$valor"))),
                // 2º agrupamento: por competição, já com cada aposta contada uma única vez
                new Document("$group", new Document("_id", "$_id.competicao")
                        .append("total_apostas", new Document("$sum", 1))
                        .append("volume_total", new Document("$sum", "$valor"))
                        .append("ticket_medio", new Document("$avg", "$valor"))),
                lookup("competicao", "_id", "comp"),
                new Document("$unwind", "$comp"),
                lookup("esporte", "comp.esporte", "esp"),
                new Document("$unwind", "$esp"),
                new Document("$sort", new Document("volume_total", -1))
        );

        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Document d : agregar("aposta", pipeline)) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("codcompeticao", d.get("_id"));
            r.put("nome_competicao", d.get("comp", Document.class).get("nome"));
            r.put("nome_esporte", d.get("esp", Document.class).get("nome"));
            r.put("total_apostas", d.get("total_apostas"));
            r.put("volume_total", decimal(d.get("volume_total")));
            r.put("ticket_medio", arredondar(decimal(d.get("ticket_medio"))));
            linhas.add(r);
        }
        return linhas;
    }

    // Relatório 3: Desempenho e contagem de eventos por competidor
    public List<Map<String, Object>> participacaoCompetidores() {
        List<Document> pipeline = List.of(
                // Eventos cujo array 'competidores' contém o _id do competidor (equivalente ao LEFT JOIN)
                lookup("evento_esportivo", "_id", "competidores", "eventos"),
                new Document("$project", new Document("nome", 1).append("tipo", 1)
                        .append("total_participacoes", new Document("$size", "$eventos"))
                        .append("eventos_finalizados", contarPorStatus("FINALIZADO"))
                        .append("eventos_agendados", contarPorStatus("AGENDADO"))
                        .append("eventos_ao_vivo", contarPorStatus("AO_VIVO"))),
                new Document("$sort", new Document("total_participacoes", -1).append("nome", 1))
        );

        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Document d : agregar("competidor", pipeline)) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("codcompetidor", d.get("_id"));
            r.put("nome_competidor", d.get("nome"));
            r.put("tipo_competidor", d.get("tipo"));
            r.put("total_participacoes", d.get("total_participacoes"));
            r.put("eventos_finalizados", d.get("eventos_finalizados"));
            r.put("eventos_agendados", d.get("eventos_agendados"));
            r.put("eventos_ao_vivo", d.get("eventos_ao_vivo"));
            linhas.add(r);
        }
        return linhas;
    }

    // Relatório 4: Análise estatística de odds (média, mínima, máxima) por mercado
    public List<Map<String, Object>> oddMediaPorEsporteMercado() {
        List<Document> pipeline = List.of(
                lookup("mercado", "mercado", "merc"),
                new Document("$unwind", "$merc"),
                lookup("evento_esportivo", "merc.evento", "evento"),
                new Document("$unwind", "$evento"),
                lookup("competicao", "evento.competicao", "comp"),
                new Document("$unwind", "$comp"),
                lookup("esporte", "comp.esporte", "esp"),
                new Document("$unwind", "$esp"),
                new Document("$group", new Document("_id", new Document("esporte", "$esp.nome").append("mercado", "$merc.tipo"))
                        .append("total_opcoes", new Document("$sum", 1))
                        .append("odd_media", new Document("$avg", "$odd"))
                        .append("odd_minima", new Document("$min", "$odd"))
                        .append("odd_maxima", new Document("$max", "$odd"))),
                new Document("$sort", new Document("_id.esporte", 1).append("_id.mercado", 1))
        );

        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Document d : agregar("opcao_aposta", pipeline)) {
            Document chave = d.get("_id", Document.class);
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("nome_esporte", chave.get("esporte"));
            r.put("tipo_mercado", chave.get("mercado"));
            r.put("total_opcoes", d.get("total_opcoes"));
            r.put("odd_media", arredondar(decimal(d.get("odd_media"))));
            r.put("odd_minima", decimal(d.get("odd_minima")));
            r.put("odd_maxima", decimal(d.get("odd_maxima")));
            linhas.add(r);
        }
        return linhas;
    }

    // Relatório 5: Ranking de lucro/prejuízo dos usuários considerando apostas liquidadas
    public List<Map<String, Object>> rankingLucroUsuarios() {
        Document ganha = new Document("$eq", List.of("$status", "GANHA"));
        List<Document> pipeline = List.of(
                new Document("$match", new Document("status", new Document("$in", List.of("GANHA", "PERDIDA")))),
                new Document("$group", new Document("_id", "$usuario")
                        .append("total_apostas_liquidadas", new Document("$sum", 1))
                        .append("apostas_ganhas", new Document("$sum", new Document("$cond", List.of(ganha, 1, 0))))
                        .append("total_investido", new Document("$sum", "$valor"))
                        .append("total_retornado", new Document("$sum",
                                new Document("$cond", List.of(ganha, "$valorRetorno", 0))))
                        .append("saldo_lucro", new Document("$sum", new Document("$cond", List.of(ganha,
                                new Document("$subtract", List.of("$valorRetorno", "$valor")),
                                new Document("$multiply", List.of("$valor", -1))))))),
                lookup("usuario", "_id", "usr"),
                new Document("$unwind", "$usr"),
                new Document("$sort", new Document("saldo_lucro", -1))
        );

        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Document d : agregar("aposta", pipeline)) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("codusuario", d.get("_id"));
            r.put("nome", d.get("usr", Document.class).get("nome"));
            r.put("total_apostas_liquidadas", d.get("total_apostas_liquidadas"));
            r.put("apostas_ganhas", d.get("apostas_ganhas"));
            r.put("total_investido", decimal(d.get("total_investido")));
            r.put("total_retornado", decimal(d.get("total_retornado")));
            r.put("saldo_lucro", decimal(d.get("saldo_lucro")));
            linhas.add(r);
        }
        return linhas;
    }

    private List<Document> agregar(String colecao, List<Document> pipeline) {
        return mongoTemplate.getCollection(colecao).aggregate(pipeline).into(new ArrayList<>());
    }

    // Estágio $lookup que busca na coleção estrangeira pelo _id referenciado
    private static Document lookup(String colecao, String campoLocal, String alias) {
        return lookup(colecao, campoLocal, "_id", alias);
    }

    private static Document lookup(String colecao, String campoLocal, String campoEstrangeiro, String alias) {
        return new Document("$lookup", new Document("from", colecao)
                .append("localField", campoLocal)
                .append("foreignField", campoEstrangeiro)
                .append("as", alias));
    }

    // Conta os eventos do array '$eventos' com o status informado (equivalente ao COUNT(CASE WHEN ...))
    private static Document contarPorStatus(String status) {
        return new Document("$size", new Document("$filter", new Document("input", "$eventos")
                .append("as", "e")
                .append("cond", new Document("$eq", List.of("$$e.status", status)))));
    }

    private static BigDecimal decimal(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof Decimal128 d) {
            return d.bigDecimalValue();
        }
        return new BigDecimal(valor.toString());
    }

    private static BigDecimal arredondar(BigDecimal valor) {
        return valor == null ? null : valor.setScale(2, RoundingMode.HALF_UP);
    }

    private static String formatarData(Date data) {
        return data == null ? null : LocalDateTime.ofInstant(data.toInstant(), ZoneId.systemDefault()).format(FMT_DATA);
    }
}
