package hu.mik.pte.prog5.zh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public class StudentDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    @Email
    private String email;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
