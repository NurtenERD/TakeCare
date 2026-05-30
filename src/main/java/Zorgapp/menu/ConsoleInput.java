package Zorgapp.menu;

import java.util.Scanner;

public class ConsoleInput {
    public static final int NO_INPUT = -2;

    public int readChoice(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("Geen invoer ontvangen. Programma stopt.");
            return NO_INPUT;
        }

        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ongeldige invoer. Gebruik alleen cijfers.");
            return -1;
        }
    }

    public double readDouble(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("Geen invoer ontvangen. Terug naar het menu.");
            return Double.NaN;
        }

        try {
            return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            System.out.println("Ongeldige invoer. Gebruik een geldig getal.");
            return Double.NaN;
        }
    }

    public boolean askYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return false;
            }
            String answer = scanner.nextLine().trim().toLowerCase();
            if ("j".equals(answer) || "ja".equals(answer)) {
                return true;
            }
            if ("n".equals(answer) || "nee".equals(answer)) {
                return false;
            }
            System.out.println("Antwoord met j of n.");
        }
    }
}
