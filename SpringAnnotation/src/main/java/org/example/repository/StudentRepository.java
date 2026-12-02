package org.example.repository;

import org.example.entity.Student;
import org.springframework.stereotype.Repository;


@Repository(value = StudentRepository.STUDENT_REPOSITORY_ID)
public class StudentRepository implements Repo{
    public final static String STUDENT_REPOSITORY_ID = "StudentRepository";

    public void save(Student s){
        System.out.println("Saving new Student...!");
        System.out.println("Student Name: " + s.getFirstName() + " " + s.getLastName() + " Grade: " + s.getGrade());
    }
}
