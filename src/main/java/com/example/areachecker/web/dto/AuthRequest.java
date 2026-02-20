package com.example.areachecker.web.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @NotBlank(message = "Поле логин не должно быть пустым") String username,
        @NotBlank(message = "Поле пароль не должно быть пустым") String password
) {}
