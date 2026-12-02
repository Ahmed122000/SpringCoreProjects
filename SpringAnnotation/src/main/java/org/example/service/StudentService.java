package org.example.service;

import org.example.entity.Student;
import org.example.repository.Repo;
import org.example.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

@Service(value = StudentService.STUDENT_SERVICE_ID)
@Scope()
public class StudentService {

    public final static String STUDENT_SERVICE_ID ="StudentService";

    private final Repo repository;

    @Autowired
    public StudentService(@Qualifier(StudentRepository.STUDENT_REPOSITORY_ID) Repo studentRepository){

        this.repository = studentRepository;
    }


    public void saveStudent(Student student){
        repository.save(student);
    }
}
