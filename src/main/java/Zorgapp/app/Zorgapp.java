package Zorgapp.app;

import Zorgapp.menu.Administration;
import Zorgapp.menu.MenuPrinter;
import Zorgapp.menu.RoleMenuOption;
import Zorgapp.model.User;
import Zorgapp.model.UserFactory;
import Zorgapp.model.UserRole;

import java.util.Scanner;

public class Zorgapp {
    private static final UserFactory USER_FACTORY = new UserFactory();
    private static final MenuPrinter MENU_PRINTER = new MenuPrinter();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        UserRole selectedRole = chooseRole(scanner);
        if (selectedRole == null) {
            scanner.close();
            return;
        }
        User user = USER_FACTORY.createUser(selectedRole);

        System.out.format("Current user: [%d] %s - rol: %s%n",
                user.getUserID(),
                user.getUserName(),
                user.getRole());

        Administration administration = new Administration(user);
        administration.menu(scanner);
        scanner.close();
    }

    private static UserRole chooseRole(Scanner scanner) {
        while (true) {
            MENU_PRINTER.printRoleMenu();

            if (!scanner.hasNextLine()) {
                System.out.println("Geen invoer ontvangen. Programma stopt.");
                return null;
            }

            String input = scanner.nextLine().trim();
            RoleMenuOption option = RoleMenuOption.fromChoice(input);
            if (option != null) {
                return option.getRole();
            }
            System.out.println("Ongeldige keuze. Kies 1 t/m 4.");
        }
    }

}
