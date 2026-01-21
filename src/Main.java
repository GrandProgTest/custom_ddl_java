import configs.DatabaseConfig;
import ddlauto.CreateTables;
import ddlauto.AlterTables;
import dev.Order;
import dev.OrderDetails;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String url = String.format("jdbc:mysql://%s:%d/%s",
                DatabaseConfig.getServer(),
                DatabaseConfig.getPort(),
                DatabaseConfig.getSchema());

        try (Connection connection = DriverManager.getConnection(
                url,
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword())) {

            System.out.println("Connected to database successfully!");

            List<Class<?>> entities = Arrays.asList(Order.class, OrderDetails.class);

            CreateTables createTables = new CreateTables(connection, DatabaseConfig.getSchema());
            createTables.createTablesForEntities(entities);

            AlterTables alterTables = new AlterTables(connection, DatabaseConfig.getSchema());
            alterTables.alterTablesForEntities(entities);

            System.out.println("Database operations completed successfully!");

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
