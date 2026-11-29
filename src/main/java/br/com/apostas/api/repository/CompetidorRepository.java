package br.com.apostas.api.repository;

import br.com.apostas.api.model.Competidor;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data MongoDB para a coleção 'competidor'.
 */
@Repository
public interface CompetidorRepository extends MongoRepository<Competidor, Integer> {

    List<Competidor> findByTipoIgnoreCase(String tipo);
}
