/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

/**
 *
 * @author saed moftah
 */
public class Librarian extends Person {

    private String employeeNumber;

    public Librarian(int id, String name, String phone,
                     String employeeNumber) {

        super(id, name, phone);

        this.employeeNumber = employeeNumber;
    }

    public void displayLibrarianInfo() {

        displayInfo();

        System.out.println("Employee Number: "
                           + employeeNumber);
    }
}