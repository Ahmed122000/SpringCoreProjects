package org.example.repository;


import org.example.annotations.SkipFromScanning;
import org.example.entity.Student;
import org.springframework.stereotype.Repository;

@SkipFromScanning
@Repository(value="TeacherRepository")
public class TeacherRepository implements Repo{

    public final static String TEACHER_REPOSITORY_ID = "TeacherRepository";

    @Override
    public void save(Student s) {

    }
}
