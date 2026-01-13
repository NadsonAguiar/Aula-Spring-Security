package dev.nadson.security.repository;

import dev.nadson.security.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

/* Sexto passo: Criado o repository para fazer a conexão com o meu banco de dados */
public interface UserRepository extends JpaRepository<User,Long> {

    /* Criado com um Optional com tipo userdetails porque ele vai ter todos os detalhes do nosso usuário, ja que nossa classe
     implementa UserDetails */
    Optional<UserDetails> findUserByEmail(String email);

}
