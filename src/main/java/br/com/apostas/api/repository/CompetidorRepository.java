package br.com.apostas.api.repository;

import br.com.apostas.api.model.Competidor;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetidorRepository extends MongoRepository<Competidor, Integer> {

    List<Competidor> findByTipoIgnoreCase(String tipo);
}
