package br.com.apostas.api.repository;

import br.com.apostas.api.model.Esporte;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório Spring Data MongoDB para a coleção 'esporte'.
 */
@Repository
public interface EsporteRepository extends MongoRepository<Esporte, Integer> {

    Optional<Esporte> findByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCase(String nome);
}
