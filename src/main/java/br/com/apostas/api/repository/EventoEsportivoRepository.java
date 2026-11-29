package br.com.apostas.api.repository;

import br.com.apostas.api.model.EventoEsportivo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data MongoDB para a coleção 'evento_esportivo'.
 */
@Repository
public interface EventoEsportivoRepository extends MongoRepository<EventoEsportivo, Integer> {

    List<EventoEsportivo> findByStatusIgnoreCase(String status);

    @Query("{ 'competicao': ?0 }")
    List<EventoEsportivo> findByCompeticaoCodcompeticao(Integer codcompeticao);

    @Query(value = "{ 'competicao': ?0 }", exists = true)
    boolean existsByCompeticaoCodcompeticao(Integer codcompeticao);

    @Query("{ 'competidores': ?0 }")
    // Eventos cujo array 'competidores' contém o _id informado
    List<EventoEsportivo> findByCompetidor(Integer codcompetidor);

    @Query(value = "{ 'competidores': ?0 }", exists = true)
    boolean existsByCompetidor(Integer codcompetidor);
}
