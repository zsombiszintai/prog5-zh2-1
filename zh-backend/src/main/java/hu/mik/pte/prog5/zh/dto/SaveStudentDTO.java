package hu.mik.pte.prog5.zh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record SaveStudentDTO(@NotBlank String name, @NotBlank @Email String email) {}
