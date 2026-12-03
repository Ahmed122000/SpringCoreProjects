package org.example.repository;

import org.example.entity.Student;

public class StudentRepository implements Repo{

    public void save(Student s){
        System.out.println("Saving new Student...!");
        System.out.println("Student Name: " + s.getFirstName() + " " + s.getLastName() + " Grade: " + s.getGrade());
    }
}
