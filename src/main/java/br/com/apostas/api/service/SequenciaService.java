package br.com.apostas.api.service;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

/**
 * Gera chaves inteiras auto-incrementadas (equivalente às SEQUENCES do PostgreSQL).
 * Cada coleção possui um documento na coleção 'contadores': { _id: "<colecao>", seq: <ultimo valor> }.
 */
@Service
@RequiredArgsConstructor
public class SequenciaService {

    private static final String COLECAO_CONTADORES = "contadores";

    private final MongoTemplate mongoTemplate;

    // Incrementa o contador de forma atômica ($inc + findAndModify) e devolve o novo valor
    public Integer proximoId(String nomeSequencia) {
        Document contador = mongoTemplate.findAndModify(
                Query.query(Criteria.where("_id").is(nomeSequencia)),
                new Update().inc("seq", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Document.class,
                COLECAO_CONTADORES);
        return ((Number) contador.get("seq")).intValue();
    }
}
