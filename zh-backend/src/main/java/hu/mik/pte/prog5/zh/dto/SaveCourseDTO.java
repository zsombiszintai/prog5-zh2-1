package hu.mik.pte.prog5.zh.dto;

import jakarta.validation.constraints.NotBlank;

public class SaveCourseDTO {
    @NotBlank
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
