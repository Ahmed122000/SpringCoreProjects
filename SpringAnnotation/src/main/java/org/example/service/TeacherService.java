package org.example.service;


import org.example.annotations.SkipFromScanning;
import org.example.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@SkipFromScanning
@Service(value="TeacherService")
public class TeacherService {

    public final static String TEACHER_SERVICE_ID = "TeacherService";

    private final TeacherRepository teacherRepository;

    @Autowired
    public TeacherService(TeacherRepository teacherRepository){
        this.teacherRepository = teacherRepository;
    }
}
