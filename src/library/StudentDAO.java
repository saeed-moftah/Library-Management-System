
package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Handles student registration in the library database.
 */
public class StudentDAO {

    /**
     * Registers a new student.
     *
     * @param name student's full name
     * @param phone student's phone number
     * @param studentNumber student's university number
     * @return true if registration succeeds
     */
    public boolean addStudent(String name, String phone,
                              String studentNumber) {

        String personSQL =
            "INSERT INTO Persons (Name, Phone, PersonType) "
          + "VALUES (?, ?, 'Student')";

        String studentSQL =
            "INSERT INTO Students (StudentId, StudentNumber) "
          + "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int personId;

                try (PreparedStatement ps = con.prepareStatement(
                        personSQL,
                        PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name);
                    ps.setString(2, phone);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                "Could not get student ID."
                            );
                        }
                        personId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps =
                         con.prepareStatement(studentSQL)) {

                    ps.setInt(1, personId);
                    ps.setString(2, studentNumber);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                System.out.println(
                    "Student registration failed: " + e.getMessage()
                );
                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }
}

