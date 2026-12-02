package com.hotel.app;

import com.hotel.cli.ConsoleInput;
import com.hotel.cli.ConsoleOutput;
import com.hotel.cli.MainMenu;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point for the command-line hotel
 * management application.
 */
public final class CLIApplication {

    /**
     * Prevents instantiation of the application entry class.
     */
    private CLIApplication() {
    }

    /**
     * Initializes the application context and starts
     * the command-line user interface.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            ApplicationContext context =
                    new ApplicationContext();

            ConsoleInput input =
                    new ConsoleInput(scanner);

            MainMenu mainMenu =
                    new MainMenu(context, input);

            mainMenu.show();

        } catch (NoSuchElementException e) {

            ConsoleOutput.info("Input closed. Exiting.");
        }
    }
}