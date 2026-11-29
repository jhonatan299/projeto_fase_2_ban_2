package br.com.apostas.api.repository;

import br.com.apostas.api.model.Competicao;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data MongoDB para a coleção 'competicao'.
 */
@Repository
public interface CompeticaoRepository extends MongoRepository<Competicao, Integer> {

    @Query("{ 'esporte': ?0 }")
    List<Competicao> findByEsporteCodesporte(Integer codesporte);

    @Query(value = "{ 'esporte': ?0 }", exists = true)
    // Substitui a FK competicao.codesporte: verifica se o esporte ainda é referenciado
    boolean existsByEsporteCodesporte(Integer codesporte);
}
