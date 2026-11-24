package za.co.capitec.Case_management.config;

import org.flywaydb.core.Flyway;

public class FlywayRepairRunner {

    public static void main(String[] args) {

        Flyway flyway = Flyway.configure()
                .dataSource(
                        "jdbc:postgresql://localhost:5432/capitec_booking",
                        "postgres",
                        "postgres"
                )
                .locations("classpath:db/migration")
                .load();

        flyway.migrate();

        System.out.println("Flyway repair successful!");
    }
}

