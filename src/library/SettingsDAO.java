
package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SettingsDAO {

    public int getBorrowingDays() {
        String sql = "SELECT BorrowingDays FROM LibrarySettings WHERE SettingId = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("BorrowingDays");
            }

        } catch (SQLException e) {
            System.out.println("Settings Error: " + e.getMessage());
        }

        return 14;
    }

    public double getDailyFine() {
        String sql = "SELECT DailyFine FROM LibrarySettings WHERE SettingId = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("DailyFine");
            }

        } catch (SQLException e) {
            System.out.println("Settings Error: " + e.getMessage());
        }

        return 2.0;
    }

    public boolean saveSettings(int days, double fine) {

        if (days <= 0 || fine < 0) {
            return false;
        }

        String sql = """
            UPDATE LibrarySettings
            SET BorrowingDays = ?, DailyFine = ?
            WHERE SettingId = 1
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, days);
            ps.setDouble(2, fine);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Save Settings Error: " + e.getMessage());
            return false;
        }
    }
}
