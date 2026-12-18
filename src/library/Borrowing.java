/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;
import java.time.LocalDate;
/**
 *
 * @author saed moftah
 */
public class Borrowing {
   


    private int borrowingId;
    private Student student;
    private Book book;

    private LocalDate borrowDate;
    private LocalDate returnDate;
    private LocalDate actualReturnDate;

    // Constructor
    public Borrowing(int borrowingId,
                     Student student,
                     Book book,
                     int borrowingDays) {

        if (!book.isAvailable()) {
            throw new IllegalStateException(
                "Book is not available!"
            );
        }

        this.borrowingId = borrowingId;
        this.student = student;
        this.book = book;

        this.borrowDate = LocalDate.now();

        this.returnDate =
            borrowDate.plusDays(borrowingDays);

        book.borrowBook();
    }

    // Display borrowing information
    public void displayBorrowingInfo() {

        System.out.println("Borrowing ID: "
                           + borrowingId);

        System.out.println("Student: "
                           + student.getName());

        System.out.println("Book ID: "
                           + book.itemId);

        System.out.println("Borrow Date: "
                           + borrowDate);

        System.out.println("Return Date: "
                           + returnDate);
    }

    // Return book
    public void returnBorrowedBook() {

        if (actualReturnDate != null) {
            System.out.println(
                "Book has already been returned!"
            );
            return;
        }

        book.returnBook();

        actualReturnDate = LocalDate.now();

        System.out.println(
            "Return date: " + actualReturnDate
        );
    }
}