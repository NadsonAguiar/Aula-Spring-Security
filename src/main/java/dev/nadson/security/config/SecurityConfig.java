package dev.nadson.security.config;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration // Essa anotação vai dizer para o Spring que essa classe tem um bean de configuração
@EnableWebSecurity // Essa anotação vai ativar a segurança ‘web’, e vai nos permitir criar o nosso próprio metodo de acesso
/* Oitavo passo: Criado a nossa classe "SecurityConfig" para fazer a organização das nossas autorizações, já que por padrão
* nosso endpoints vem todos bloqueados */
public class SecurityConfig {

    private final SecurityFilter securityFilter;

    public SecurityConfig(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    @Bean
    // Criamos o nosso metodo de filtros de segurança
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
      return http
                .csrf(csrf -> csrf.disable()) // Desativa a proteção CSRF
                .cors(cors  -> cors.configure(http)) // Configura o cors
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Estamos a definir que não haverá sessão a cada requisição
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll() // Permitindo também na tela de erro
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll() // Estou dizendo que tudo que foi post auth/login é permitido sem ‘token’
                        .requestMatchers(HttpMethod.POST,"/auth/register").permitAll() // No meu auth/register também é permitido sem 'token'
                        .anyRequest().authenticated()) // Já em todas as minhas outras rotas é precisa estar autenticado
              .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class) // Adicionamos nosso filtro no final
              .build();
    }


    @Bean
    // Criamos nosso AuthenticationManager que recebe um authenticationConfiguration, pois ira servir para o nosso Authentication em /login no AuthController
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
            return  authenticationConfiguration.getAuthenticationManager();
    }


    @Bean
    // Criei o tipo de password que vou utilizar
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }



}
