package dev.nadson.security.dto.request;

import jakarta.validation.constraints.NotEmpty;

/*
Segundo passo: Foi criado um DTO chamado "LoginRequest" para receber um email e senha
*/
public record LoginRequest(@NotEmpty(message = "Email é obrigatório") String email,
                           @NotEmpty(message = "Senha é obrigatória") String password) {
}
