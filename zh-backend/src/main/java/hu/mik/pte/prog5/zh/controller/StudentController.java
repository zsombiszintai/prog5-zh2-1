package hu.mik.pte.prog5.zh.controller;

import hu.mik.pte.prog5.zh.dto.StudentDTO;
import hu.mik.pte.prog5.zh.dto.SaveStudentDTO;
import hu.mik.pte.prog5.zh.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Student management")
public class StudentController {

    private final StudentService studentService;
    private final ModelMapper mapper;

    public StudentController(StudentService studentService, ModelMapper mapper) {
        this.studentService = studentService;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "List students")
    public List<StudentDTO> listAllStudents() {
        return studentService.listAllStudents();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Load a student")
    public StudentDTO loadStudent(@PathVariable Long id) {
        return studentService.loadStudent(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a student")
    public StudentDTO createStudent(@Valid @RequestBody StudentDTO dto) {
        return studentService.createStudent(mapper.map(dto, SaveStudentDTO.class));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a student")
    public StudentDTO editStudent(@PathVariable Long id, @Valid @RequestBody StudentDTO dto) {
        return studentService.updateStudent(id, mapper.map(dto, SaveStudentDTO.class));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a student")
    public void deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
    }
}
