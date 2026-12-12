package hu.mik.pte.prog5.zh.dto;

import jakarta.validation.constraints.NotBlank;

public record SaveCourseDTO(@NotBlank String name) {}
