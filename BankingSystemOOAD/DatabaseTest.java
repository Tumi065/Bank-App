package BankingSystemOOAD.test;
 
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
 
import BankingSystemOOAD.dao.CustomerDAO;
import BankingSystemOOAD.dao.DatabaseConnection;
import BankingSystemOOAD.dao.DatabaseInitializer;
import BankingSystemOOAD.model.Customer;
 
public class DatabaseTest {
 
    public static void main(String[] args) throws Exception {
 
        System.out.println("TEST 1: DatabaseConnection");
        Connection conn = DatabaseConnection.getConnection();
        System.out.println(conn != null ? "PASS - connected to banking.db" : "FAIL - no connection");
        conn.close();
 
        System.out.println("\nTEST 2: DatabaseInitializer");
        DatabaseInitializer.initializeDatabase();
        int tables = count("SELECT COUNT(*) FROM sqlite_master WHERE name IN ('Customers','Accounts','Transactions')");
        System.out.println(tables == 3 ? "PASS - Customers, Accounts and Transactions tables exist"
                                       : "FAIL - expected 3 tables, found " + tables);
 
        System.out.println("\nTEST 3: CustomerDAO");
        update("DELETE FROM Customers WHERE CustomerID = 'TEST1'");
        new CustomerDAO().saveCustomer(
                new Customer("TEST1", "Test User", "12 Main Rd", "71234567", "test_user", "pass1234"));
        int saved = count("SELECT COUNT(*) FROM Customers WHERE CustomerID = 'TEST1' AND Name = 'Test User'");
        System.out.println(saved == 1 ? "PASS - customer was saved and read back from the database"
                                      : "FAIL - customer was not found");
        update("DELETE FROM Customers WHERE CustomerID = 'TEST1'");
    }
 
    private static int count(String sql) throws Exception {
        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
 
    private static void update(String sql) throws Exception {
        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate(sql);
        }
    }
}