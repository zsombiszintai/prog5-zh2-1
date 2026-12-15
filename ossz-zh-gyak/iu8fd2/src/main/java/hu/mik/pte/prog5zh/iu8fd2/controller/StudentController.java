package hu.mik.pte.prog5zh.iu8fd2.controller;

import hu.mik.pte.prog5zh.iu8fd2.dto.StudentDTO;
import hu.mik.pte.prog5zh.iu8fd2.dto.SaveStudentDTO;
import hu.mik.pte.prog5zh.iu8fd2.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "http://localhost:4200")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }

    @GetMapping
    public List<StudentDTO> listStudents(){
        return studentService.listAllStudents();
    }

    @GetMapping("/{id}")
    public StudentDTO loadStudent(@PathVariable Long id){
        return studentService.loadStudent(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentDTO createStudent(@RequestBody SaveStudentDTO dto){
        return studentService.createStudent(dto);
    }

    @PutMapping("/{id}")
    public StudentDTO editStudent(@PathVariable Long id, @RequestBody SaveStudentDTO dto){
        return studentService.updateStudent(id,dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void deleteStudent(@PathVariable Long id){
        studentService.deleteStudent(id);
    }

}
