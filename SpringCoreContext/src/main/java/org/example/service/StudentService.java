package org.example.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.example.entity.Student;
import org.example.repository.Repo;


public class StudentService {

    private final Repo repository;
    public StudentService(Repo studentRepository){

        this.repository = studentRepository;
    }

    public Repo getRepository(){
        return this.repository;
    }

    public void saveStudent(Student student){
        repository.save(student);
    }

}
