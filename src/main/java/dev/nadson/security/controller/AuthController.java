package dev.nadson.security.controller;

import dev.nadson.security.config.TokenConfig;
import dev.nadson.security.dto.request.LoginRequest;
import dev.nadson.security.dto.request.RegisterUserRequest;
import dev.nadson.security.dto.response.LoginResponse;
import dev.nadson.security.dto.response.RegisterUserResponse;
import dev.nadson.security.model.User;
import dev.nadson.security.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
/* Sétimo passo: Criado a nossa classe authcontroller para controlar o login e registry */
public class AuthController {

    private final UserRepository userRepository;
    /* Por eu criar uma classe de configuração que tem um Bean do tipo passwordEncoder, o Spring automaticamente encontra ela
    para fazer o encoder da nossa senha */
    private final PasswordEncoder passwordEncoder;
    // Essa classe vai ser responsável pela gestão da nossa autenticação
    private final AuthenticationManager authenticationManager;
    // Essa classe vai trazer o nosso ‘token’
    private final TokenConfig tokenConfig;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, TokenConfig tokenConfig) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenConfig = tokenConfig;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        // Crio o Username para que o Spring autentique o usuário usando o email e senha
        UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(request.email(), request.password());

        /* O 'authenticationManager' esta configurado pelo 'AuthenticationConfig' do Spring, que vai trabalhar com um 'AuthenticationProvider', ele precisa
        encontrar alguém que trabalhe via 'UsernamePasswordAuthenticationToken', e quem consegue trabalhar com ela é a uma classe do spring interna 'DaoAuthenticationProvider'
        e ela é nada, mas que um 'UserDetailService', e no nosso caso quem implementa essa classe é nossa 'AuthConfig', que passa um metodo para passar o UserName e buscar no banco de dados*/
        Authentication authentication = authenticationManager.authenticate(userAndPass);

        // Assim pego o ‘user’
        User user = (User) authentication.getPrincipal();

        // passo meu ‘user’ para o meu ‘token’ gerado
        String token = tokenConfig.generateToken(user);

        // Retorno meu LoginResponse
        return  ResponseEntity.ok(new LoginResponse(token));
    }

    // Aqui já criamos organizamos a classe para receber o nosso usuário
    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponse> register(@Valid @RequestBody RegisterUserRequest request){
        // Estamos criando um ‘user’
        User newUser = new User();
        // Estamos passando a senha, mas usando enconde
        newUser.setPassword(passwordEncoder.encode(request.password()));
        // Estamos a guardar o email
        newUser.setEmail(request.email());
        // E também o nome
        newUser.setName(request.name());


        // Usar para salvar
        userRepository.save(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(new RegisterUserResponse(newUser.getName(), newUser.getEmail()));
    }
}
