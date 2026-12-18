/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
/**
 *
 * @author saed moftah
 */
public class Fine {
    
    private int fineId;
    private double dailyRate;
    private long lateDays;
    private double totalFine;

    // Constructor
    public Fine(int fineId, double dailyRate) {

        this.fineId = fineId;
        this.dailyRate = dailyRate;
    }

    // Calculate fine
    public double calculateFine(
            LocalDate dueDate,
            LocalDate actualReturnDate) {

        if (actualReturnDate.isBefore(dueDate)) {
            lateDays = 0;
        } else {
            lateDays = ChronoUnit.DAYS.between(
                dueDate, actualReturnDate
            );
        }

        totalFine = lateDays * dailyRate;

        return totalFine;
    }

    // Display fine information
    public void displayFineInfo() {

        System.out.println("Fine ID: " + fineId);

        System.out.println("Late Days: " + lateDays);

        System.out.println("Daily Rate: " + dailyRate);

        System.out.println("Total Fine: " + totalFine);
    }
}