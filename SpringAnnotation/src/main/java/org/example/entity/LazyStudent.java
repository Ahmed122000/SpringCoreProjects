package org.example.entity;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
@Component
@Lazy
public class LazyStudent{

    public LazyStudent(){
        System.out.println("This is a lazy student created");
    }
}
