package dev.nadson.security.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import dev.nadson.security.model.User;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

// Décimo passo: Crio uma classe para configurar o meu ‘token’ JWT
@Component
public class TokenConfig {

    //Crio a minha secret que vai ser passada para o meu algoritmo
    private String secret = "secret";

    // Classe para gerar o Token
    public String generateToken(User user) {

        // Meu algoritmo
        Algorithm algorithm = Algorithm.HMAC256(secret);

        // Retorno o meu JWT criado
        return JWT.create()
                .withClaim("userId", user.getId())
                .withSubject(user.getEmail())
                .withExpiresAt(Instant.now().plusSeconds(86400)) // Data de expiração do ‘token’
                .withIssuedAt(Instant.now()) // Data criação do ‘token’
                .sign(algorithm);
    }


    public Optional<JWTUserData> validateToken(String token) {
        try {
        // Usa a mesma secret que gerou o token para validar
        Algorithm algorithm = Algorithm.HMAC256(secret);

        // Exige o algoritmo HMAC256
        DecodedJWT decode = JWT.require(algorithm)
                 // Constrói o verificador
                .build()
                // Verifica se o token é válido
                .verify(token);

        // Constrói um objeto JWTUserData com os dados que estavam dentro do ‘token’.
        return Optional.of(JWTUserData.builder()
                        .userId(decode.getClaim("userId").asLong()) // Pega o claim "userId"
                        .email(decode.getSubject()) // Pega o subject (email)
                        .build());
        }
        catch (JWTVerificationException e) {
            return Optional.empty(); // Token inválido/expirado
        }
    }
}
