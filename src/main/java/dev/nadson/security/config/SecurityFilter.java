package dev.nadson.security.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.util.Strings;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
// Décimo primeiro passo: Criar o nosso 'SecurityFilter' para configurar o acesso ao ‘token’
public class SecurityFilter extends OncePerRequestFilter {
    private final TokenConfig tokenConfig;

    public SecurityFilter(TokenConfig tokenConfig) {
        this.tokenConfig = tokenConfig;
    }


    @Override
    // Toda a requisição que eu realizar no meu request, vai cair aqui primeiro, e ele vai fazer a validação do nosso token
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");
        // Verifica se existe o meu header e se ele começa com Bearer
        if (Strings.isNotEmpty(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
            // Aqui eu corto o meu Bearer para contar pegar somente o token
            String token = authorizationHeader.substring("Bearer ".length());
            // Validação do ‘token’, chama 'tokenConfig'
            Optional<JWTUserData> optUser = tokenConfig.validateToken(token);
            // Se Optional não está vazio = token válido
            if(optUser.isPresent()) {
                // userData agora tem: userId e email
                JWTUserData userData = optUser.get();
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userData, // Principal (dados do usuário)
                        null, // Credentials (não precisamos da senha aqui)
                        null // Authorities (permissões - pode adicionar depois)
                );
                // Registra usuário como autenticado, informando ao Spring Security que este usuário está autenticado nesta requisição
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            // continua para o controller com usuário autenticado
            filterChain.doFilter(request, response);
        }
        else {
            filterChain.doFilter(request, response);
        }

    }
}
