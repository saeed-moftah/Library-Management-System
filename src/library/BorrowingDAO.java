
 
package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Handles book borrowing operations in the library.
 */
public class BorrowingDAO {

    /**
     * Borrows an available book for a registered student.
     *
     * @param studentId the student's ID
     * @param bookId the book's ID
     * @return true if borrowing succeeds
     */
    public boolean borrowBook(int studentId, int bookId) {

        String settingsSQL =
            "SELECT BorrowingDays FROM LibrarySettings WHERE SettingId = 1";

        String updateBookSQL =
            "UPDATE Books SET IsAvailable = 0 "
          + "WHERE BookId = ? AND IsAvailable = 1";

        String insertBorrowingSQL =
            "INSERT INTO Borrowings "
          + "(StudentId, BookId, BorrowDate, DueDate) "
          + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int borrowingDays;

                // Read borrowing period from library settings
                try (PreparedStatement ps =
                         con.prepareStatement(settingsSQL);
                     ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException(
                            "Library settings not found."
                        );
                    }

                    borrowingDays = rs.getInt("BorrowingDays");
                  
                }

              LocalDate borrowDate = LocalDate.now();
LocalDate dueDate =
    borrowDate.plusDays(borrowingDays);

// Check book availability and update its status
                // Check book availability and update its status
                try (PreparedStatement ps =
                         con.prepareStatement(updateBookSQL)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                            "Book is not available."
                        );
                    }
                }

                // Save borrowing operation
                try (PreparedStatement ps =
                         con.prepareStatement(insertBorrowingSQL)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, bookId);
                    ps.setDate(3, Date.valueOf(borrowDate));
                    ps.setDate(4, Date.valueOf(dueDate));

                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("Book borrowed successfully!");
                System.out.println("Due Date: " + dueDate);

                return true;

            } catch (SQLException e) {
                con.rollback();
                System.out.println("Borrowing failed: " + e.getMessage());
                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }
    
    
/**
 * Returns a borrowed book and calculates any late fine.
 *
 * @param borrowingId the borrowing operation ID
 * @return true if the return operation succeeds
 */
public boolean returnBook(int borrowingId) {

    String selectSQL =
        "SELECT BookId, DueDate FROM Borrowings "
      + "WHERE BorrowingId = ? AND ActualReturnDate IS NULL";

    String updateBorrowingSQL =
        "UPDATE Borrowings SET ActualReturnDate = ? "
      + "WHERE BorrowingId = ? AND ActualReturnDate IS NULL";

    String updateBookSQL =
        "UPDATE Books SET IsAvailable = 1 WHERE BookId = ?";

    String settingsSQL =
        "SELECT DailyFine FROM LibrarySettings WHERE SettingId = 1";

    String insertFineSQL =
        "INSERT INTO Fines "
      + "(BorrowingId, LateDays, DailyRate, TotalFine) "
      + "VALUES (?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try {
            int bookId;
            LocalDate dueDate;
            LocalDate actualReturnDate = LocalDate.now();

            try (PreparedStatement ps = con.prepareStatement(selectSQL)) {
                ps.setInt(1, borrowingId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                            "Borrowing not found or already returned."
                        );
                    }

                    bookId = rs.getInt("BookId");
                    dueDate = rs.getDate("DueDate").toLocalDate();
                }
            }

            int lateDays = Math.max(
                0,
                (int) java.time.temporal.ChronoUnit.DAYS.between(
                    dueDate, actualReturnDate
                )
            );

            double dailyFine = 0;

            try (PreparedStatement ps =
                     con.prepareStatement(settingsSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("Fine settings not found.");
                }

                dailyFine = rs.getDouble("DailyFine");
            }

            double totalFine = lateDays * dailyFine;

            try (PreparedStatement ps =
                     con.prepareStatement(updateBorrowingSQL)) {
                ps.setDate(1, Date.valueOf(actualReturnDate));
                ps.setInt(2, borrowingId);

                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Return update failed.");
                }
            }

            try (PreparedStatement ps =
                     con.prepareStatement(updateBookSQL)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            if (lateDays > 0) {
                try (PreparedStatement ps =
                         con.prepareStatement(insertFineSQL)) {
                    ps.setInt(1, borrowingId);
                    ps.setInt(2, lateDays);
                    ps.setDouble(3, dailyFine);
                    ps.setDouble(4, totalFine);
                    ps.executeUpdate();
                }
            }

            con.commit();

            System.out.println("Book returned successfully!");
            System.out.println("Late Days: " + lateDays);
            System.out.println("Total Fine: " + totalFine);

            return true;

        } catch (SQLException e) {
            con.rollback();
            
                System.out.println(
                    "Return failed: " + e.getMessage()
                );

                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                "Database error: " + e.getMessage()
            );

            return false;
        }
    }

}