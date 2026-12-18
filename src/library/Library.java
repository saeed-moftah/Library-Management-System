/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

import java.util.ArrayList;
/**
 *
 * @author saed moftah
 */
public class Library {
    
    private String libraryName;

    private ArrayList<Book> books;
    private ArrayList<Student> students;
    private ArrayList<Borrowing> borrowings;

    // Constructor
    public Library(String libraryName) {

        this.libraryName = libraryName;

        books = new ArrayList<>();
        students = new ArrayList<>();
        borrowings = new ArrayList<>();
    }

    // Add Book
    public void addBook(Book book) {
        books.add(book);
        System.out.println("Book added successfully!");
    }

    // Add Student
    public void addStudent(Student student) {
        students.add(student);
        System.out.println("Student added successfully!");
    }

    // Add Borrowing
    public void addBorrowing(Borrowing borrowing) {
        borrowings.add(borrowing);
        System.out.println("Borrowing recorded!");
    }

    // Display Books
    public void displayBooks() {

        System.out.println("Library: " + libraryName);

        for (Book book : books) {
            book.displayDetails();
            System.out.println("----------------");
        }
    }

    public int getBookCount() {
        return books.size();
    }

    public int getStudentCount() {
        return students.size();
    }
}
