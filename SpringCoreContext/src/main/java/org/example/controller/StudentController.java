package org.example.controller;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.example.entity.Student;
import org.example.service.StudentService;


public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }


    public void saveStudent(Student student){
        studentService.saveStudent(student);
    }

    StudentService getService(){
        return this.studentService;
    }
}
