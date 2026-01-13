package dev.nadson.security.dto.request;

import jakarta.validation.constraints.NotEmpty;

/*
Terceiro passo: Criado outro DTO de request para registrar um usuário
*/
public record RegisterUserRequest(@NotEmpty(message = "Nome é obrigatório") String name,
                                  @NotEmpty(message = "Email é obrigatório") String email,
                                  @NotEmpty(message = "Senha é obrigatória") String password) {
}
