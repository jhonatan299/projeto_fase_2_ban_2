package br.com.apostas.api.repository;

import br.com.apostas.api.model.OpcaoAposta;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data MongoDB para a coleção 'opcao_aposta'.
 */
@Repository
public interface OpcaoApostaRepository extends MongoRepository<OpcaoAposta, Integer> {

    @Query("{ 'mercado': ?0 }")
    List<OpcaoAposta> findByMercadoCodmercado(Integer codmercado);

    @Query(value = "{ 'mercado': ?0 }", exists = true)
    boolean existsByMercadoCodmercado(Integer codmercado);
}
