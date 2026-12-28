package br.com.ajufood.pedeai.repository;

import br.com.ajufood.pedeai.model.ClienteModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface ClienteRepository extends JpaRepository<ClienteModel, Integer> {


    Optional<ClienteModel> findByCpf(String cpf);


    Optional<ClienteModel> findByEmail(String email);



    boolean existsByCpf(String cpf);


    boolean existsByEmail(String email);

}
