package org.cyberbooking;

import org.cyberbooking.config.DatabaseConfig;
import org.cyberbooking.exception.DataAccessException;
import org.cyberbooking.model.*;
import org.cyberbooking.repository.inmemory.InMemoryRepository;
import org.cyberbooking.repository.jdbc.*;
import org.cyberbooking.service.ClubService;
import org.cyberbooking.ui.ConsoleUI;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            ClubService service;
            if (args.length > 0 && args[0].equals("--memory")) {
                service = new ClubService(new InMemoryRepository<>(Client::id),
                        new InMemoryRepository<>(Computer::id), new InMemoryRepository<>(Booking::id));
                service.addComputer("PC-01", Category.STANDARD);
                service.addComputer("PC-02", Category.PREMIUM);
                service.addComputer("PC-03", Category.VIP);
                System.out.println("Режим: InMemory");
            } else {
                DatabaseConfig database = new DatabaseConfig();
                service = new ClubService(new JdbcClientRepository(database),
                        new JdbcComputerRepository(database), new JdbcBookingRepository(database));
                service.clients();
                service.computers();
                service.bookings();
                System.out.println("Режим: PostgreSQL");
            }
            try (Scanner scanner = new Scanner(System.in)) {
                new ConsoleUI(service, scanner).run();
            }
        } catch (IOException | DataAccessException e) {
            System.err.println("Не удалось запустить приложение: " + e.getMessage());
            if (e.getCause() instanceof SQLException sql) {
                System.err.println(sql.getMessage());
            }
            System.exit(1);
        }
    }
}
