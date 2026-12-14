package com.lucileudo.scheduling.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@NotBlank @Size(max = 120) String name, @NotBlank @Email @Size(max = 160) String email,
		@NotBlank @Size(min = 8, max = 72, message = "Deve ter no mínimo 8 caracteres") String password) {

}
