package br.com.apostas.api.repository;

import br.com.apostas.api.model.Mercado;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data MongoDB para a coleção 'mercado'.
 */
@Repository
public interface MercadoRepository extends MongoRepository<Mercado, Integer> {

    @Query("{ 'evento': ?0 }")
    List<Mercado> findByEventoCodevento(Integer codevento);

    @Query(value = "{ 'evento': ?0 }", exists = true)
    boolean existsByEventoCodevento(Integer codevento);

    List<Mercado> findByStatusIgnoreCase(String status);
}
