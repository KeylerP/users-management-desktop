
package com.jcaa.usersmanagement;

import com.jcaa.usersmanagement.infrastructure.config.DependencyContainer;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.UserManagementCli;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.SoldierManagementCli;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.MilitaryQueryCli;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;

import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Main {

    private static final Logger log =
            LoggerFactory.getLogger(Main.class);

    public static void main(final String[] args) {

        log.info("Starting Management System...");

        DependencyContainer container = null;

        try (final Scanner scanner = new Scanner(System.in)) {

            boolean running = true;

            while (running) {

                System.out.println("\n================================");
                System.out.println(" SISTEMA DE GESTION MILITAR");
                System.out.println("================================");
                System.out.println("1. Gestion de usuarios");
                System.out.println("2. Gestion de soldados");
                System.out.println("3. Consultas del CEA");
                System.out.println("0. Salir");
                System.out.print("Seleccione una opcion: ");

                String option = scanner.nextLine().trim();

                if ("0".equals(option)) {
                    System.out.println("Hasta pronto.");
                    running = false;
                    continue;
                }

                if (!option.matches("[123]")) {
                    System.out.println("Opcion no valida.");
                    continue;
                }

                if (container == null) {
                    try {

                        container = new DependencyContainer();

                    } catch (RuntimeException e) {

                        System.out.println(
                            "\nERROR: No se pudo iniciar el sistema.");

                        System.out.println(
                            "Verifique la conexion y la configuracion.");

                        System.out.println(
                            "Puede volver a intentarlo desde el menu.");

                        continue;
                    }
                }

                try {

                    switch (option) {

                        case "1" -> new UserManagementCli(
                                container.userController(),
                                new ConsoleIO(scanner, System.out)
                        ).start();

                        case "2" -> new SoldierManagementCli(
                                container.soldierController(),
                                scanner
                        ).start();

                        case "3" -> new MilitaryQueryCli(
                                container.militaryQueryUseCase(),
                                container.reportExportService(),
                                container.reportNotificationService(),
                                scanner
                        ).start();
                    }

                } catch (RuntimeException e) {

                    System.out.println(
                        "No se pudo completar la operacion.");

                    System.out.println(
                        "Regresando al menu principal.");
                }
            }
        }
    }
}
