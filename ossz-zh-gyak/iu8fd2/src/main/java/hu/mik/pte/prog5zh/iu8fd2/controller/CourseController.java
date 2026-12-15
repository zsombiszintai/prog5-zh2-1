package hu.mik.pte.prog5zh.iu8fd2.controller;

import hu.mik.pte.prog5zh.iu8fd2.dto.CourseDTO;
import hu.mik.pte.prog5zh.iu8fd2.dto.SaveCourseDTO;
import hu.mik.pte.prog5zh.iu8fd2.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:4200")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService){
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseDTO> listCourses(){
        return courseService.listAllCourses();
    }

    @GetMapping("/{id}")
    public CourseDTO loadCourse(@PathVariable Long id){
        return courseService.loadCourse(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseDTO createCourse(@RequestBody SaveCourseDTO dto){
        return courseService.createCourse(dto);
    }

    @PutMapping("/{id}")
    public CourseDTO editCourse(@PathVariable Long id, @RequestBody SaveCourseDTO dto){
        return courseService.updateCourse(id,dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void deleteCourse(@PathVariable Long id){
        courseService.deleteCourse(id);
    }

}
