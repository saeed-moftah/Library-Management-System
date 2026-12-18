/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author saed moftah
 */
public class BookDAO {
    
    public boolean addBook(String title, String author) {

        String sql = "INSERT INTO Books (Title, Author, IsAvailable) "
                   + "VALUES (?, ?, 1)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, author);

            int result = ps.executeUpdate();

            return result > 0;

        } catch (SQLException e) {
            System.out.println("Error adding book:");
            e.printStackTrace();
            return false;
        }
    }
public void displayBooks() {

    String sql = "SELECT * FROM Books";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         java.sql.ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            System.out.println(
                rs.getInt("BookId") + " - " +
                rs.getString("Title") + " - " +
                rs.getString("Author")
            );
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
}

}
