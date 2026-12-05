package pl.fitness.adapter.cli.in;

import java.util.Scanner;

public abstract class Menu {

    protected final Scanner scanner;

    protected Menu(Scanner scanner) {
        this.scanner = scanner;
    }

    protected abstract void printMenu();

    protected abstract void handleOption(String option);

    public void run() {
        while (true) {
            printMenu();

            try {
                String option = scanner.nextLine();

                if (option.equals("0")) {
                    return;
                }

                handleOption(option);

            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }
}
