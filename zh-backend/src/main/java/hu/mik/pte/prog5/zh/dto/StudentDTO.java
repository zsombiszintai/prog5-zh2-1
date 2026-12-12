package hu.mik.pte.prog5.zh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record StudentDTO(Long id, @NotBlank String name, @NotBlank @Email String email) {}
