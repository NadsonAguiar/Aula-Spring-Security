package dev.nadson.security.controller;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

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

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(request.email(), request.password());
        Authentication authentication = authenticationManager.authenticate(userAndPass);
        return  null;
    }

    // Aqui já criamos organizamos a classe para receber o nosso usuário
    public ResponseEntity<RegisterUserResponse> register(@Valid @RequestBody RegisterUserRequest request){
        User newUser = new User();
        newUser.setPassword(passwordEncoder.encode(request.password()));
        newUser.setEmail(request.email());
        newUser.setName(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(new RegisterUserResponse(newUser.getName(), newUser.getEmail()));
    }
}
