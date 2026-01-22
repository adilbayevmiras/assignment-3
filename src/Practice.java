import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class Practice {

    static final String URL = "jdbc:postgresql://localhost:5432/dbproject"; // Убедись, что база называется dbproject
    static final String USER = "postgres";
    static final String PASSWORD = "12345";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            Class.forName("org.postgresql.Driver");

            try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

                // Создание таблицы на всякий случай
                String createTableSql = """
                    CREATE TABLE IF NOT EXISTS vehicles (
                        id SERIAL PRIMARY KEY,
                        brand VARCHAR(50) NOT NULL,
                        model VARCHAR(50) NOT NULL,
                        year INTEGER CHECK (year >= 1900),
                        price NUMERIC CHECK (price >= 0),
                        mileage INTEGER CHECK (mileage >= 0),
                        available BOOLEAN NOT NULL,
                        UNIQUE (brand, model, year)
                    );
                """;

                try (Statement st = con.createStatement()) {
                    st.execute(createTableSql);
                }

                while (true) {
                    System.out.println("""
                        
                        ===== VEHICLE MENU =====
                        1. Insert vehicle
                        2. Update vehicle
                        3. Delete vehicle
                        4. Show all vehicles
                        0. Exit
                        ========================
                        """);

                    System.out.print("Choose option: ");
                    int choice = Integer.parseInt(scanner.nextLine());

                    switch (choice) {
                        case 1 -> insertVehicle(con, scanner);
                        case 2 -> updateVehicle(con, scanner);
                        case 3 -> deleteVehicle(con, scanner);
                        case 4 -> showVehicles(con);
                        case 0 -> {
                            System.out.println("Bye 👋");
                            return;
                        }
                        default -> System.out.println("Wrong option!");
                    }
                }

            }

        } catch (Exception e) {
            System.out.println("❌ Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static void insertVehicle(Connection con, Scanner scanner) {
        String sql = "INSERT INTO vehicles (brand, model, year, price, mileage, available) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            System.out.print("Brand: ");
            String brand = scanner.nextLine();

            System.out.print("Model: ");
            String model = scanner.nextLine();

            System.out.print("Year (>=1900): ");
            int year = Integer.parseInt(scanner.nextLine());

            System.out.print("Price (>=0): ");
            BigDecimal price = new BigDecimal(scanner.nextLine());

            System.out.print("Mileage (>=0): ");
            int mileage = Integer.parseInt(scanner.nextLine());

            System.out.print("Available (true/false): ");
            boolean available = Boolean.parseBoolean(scanner.nextLine());

            ps.setString(1, brand);
            ps.setString(2, model);
            ps.setInt(3, year);
            ps.setBigDecimal(4, price);
            ps.setInt(5, mileage);
            ps.setBoolean(6, available);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ Vehicle inserted successfully.");
            } else {
                System.out.println("❌ Nothing inserted.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("❌ Duplicate vehicle (brand + model + year must be unique).");
        } catch (SQLException e) {
            System.out.println("❌ SQL error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number format. Please try again.");
        }
    }

    static void updateVehicle(Connection con, Scanner scanner) {
        String sql = "UPDATE vehicles SET brand=?, model=?, year=?, price=?, mileage=?, available=? WHERE id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            System.out.print("ID of vehicle to update: ");
            int id = Integer.parseInt(scanner.nextLine());

            System.out.print("New brand: ");
            ps.setString(1, scanner.nextLine());

            System.out.print("New model: ");
            ps.setString(2, scanner.nextLine());

            System.out.print("New year: ");
            ps.setInt(3, Integer.parseInt(scanner.nextLine()));

            System.out.print("New price: ");
            ps.setBigDecimal(4, new BigDecimal(scanner.nextLine()));

            System.out.print("New mileage: ");
            ps.setInt(5, Integer.parseInt(scanner.nextLine()));

            System.out.print("Available (true/false): ");
            ps.setBoolean(6, Boolean.parseBoolean(scanner.nextLine()));

            ps.setInt(7, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ Vehicle updated.");
            } else {
                System.out.println("❌ Vehicle not found.");
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL error: " + e.getMessage());
        }
    }

    static void deleteVehicle(Connection con, Scanner scanner) {
        String sql = "DELETE FROM vehicles WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            System.out.print("ID of vehicle to delete: ");
            int id = Integer.parseInt(scanner.nextLine());

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("🗑 Vehicle deleted.");
            } else {
                System.out.println("❌ Vehicle not found.");
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL error: " + e.getMessage());
        }
    }

    static void showVehicles(Connection con) {
        String sql = "SELECT * FROM vehicles ORDER BY id";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n=== VEHICLES ===");

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                                rs.getString("brand") + " | " +
                                rs.getString("model") + " | " +
                                rs.getInt("year") + " | $" +
                                rs.getBigDecimal("price") + " | " +
                                rs.getInt("mileage") + " km | " +
                                (rs.getBoolean("available") ? "Available" : "Not available")
                );
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL error: " + e.getMessage());
        }
    }
}
