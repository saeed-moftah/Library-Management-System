/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

/**
 *
 * @author saed moftah
 */
public class TestBookDAO {

    public static void main(String[] args) {

        BookDAO dao = new BookDAO();

        boolean result = dao.addBook(
            "Java Programming",
            "Ahmed Ali"
        );

        if (result) {
            System.out.println("Book Added Successfully!");
        } else {
            System.out.println("Failed to Add Book!");
        }
    }
}

