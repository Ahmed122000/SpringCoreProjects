package org.example.controller;

import org.example.entity.Student;
import org.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller(value = StudentController.STUDENT_CONTROLLER_ID)
public class StudentController {

    public final static String STUDENT_CONTROLLER_ID = "StudentController";

    private final StudentService studentService;

    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }


    public void saveStudent(Student student){
        studentService.saveStudent(student);
    }


}
