package se.yrgo.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewGuardian(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email, String phone,
        @NotBlank @Size(min = 6, message = "Lösenordet måste ha minst 8 tecken") String password
) {
}