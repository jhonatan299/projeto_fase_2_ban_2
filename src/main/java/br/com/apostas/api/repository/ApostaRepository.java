package br.com.apostas.api.repository;

import br.com.apostas.api.model.Aposta;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório Spring Data MongoDB para a coleção 'aposta' (itens embutidos em 'itens').
 */
@Repository
public interface ApostaRepository extends MongoRepository<Aposta, Integer> {

    @Query(value = "{ 'usuario': ?0 }", sort = "{ 'dataHora': -1 }")
    List<Aposta> findByUsuarioCodusuarioOrderByDataHoraDesc(Integer codusuario);

    @Query(value = "{ 'usuario': ?0 }", exists = true)
    boolean existsByUsuarioCodusuario(Integer codusuario);

    @Query(value = "{ 'itens.opcao': ?0 }", exists = true)
    // Verifica se alguma aposta possui item apontando para a opção informada
    boolean existsByItemOpcao(Integer codopcao);

    List<Aposta> findByStatusIgnoreCase(String status);
}
