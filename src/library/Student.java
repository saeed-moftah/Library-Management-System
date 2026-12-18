/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

/**
 *
 * @author saed moftah
 */

public class Student extends Person {

    private String studentNumber;

    public Student(int id, String name, String phone,
                   String studentNumber) {

        super(id, name, phone);

        this.studentNumber = studentNumber;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void displayStudentInfo() {

        displayInfo();

        System.out.println("Student Number: "
                           + studentNumber);
    }
}