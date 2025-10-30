import java.sql.*;
import java.util.Scanner;

public class Main {
    // Database connection details
    private static final String URL = "jdbc:mysql://bytexldb.com:5051/db_4436pfeue";
    private static final String USERNAME = "user_4436pfeue";
    private static final String PASSWORD = "p4436pfeue";
    
    private static Connection connection = null;
    private static Statement stmt = null;
    private static ResultSet rs = null;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            System.out.println("=== Java JDBC Database Application ===");
            
            while (true) {
                System.out.println("\n=== MAIN MENU ===");
                System.out.println("1. Part A: Display All Employees");
                System.out.println("2. Part B: Product CRUD Operations");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");
                
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                switch (choice) {
                    case 1:
                        displayAllEmployees();
                        break;
                    case 2:
                        productCRUDMenu();
                        break;
                    case 3:
                        System.out.println("Exiting application...");
                        closeResources();
                        return;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources();
        }
    }

    // Part A: Display all employees from Employee table
    private static void displayAllEmployees() {
        try {
            // Use DriverManager to get connection
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("\nConnected to database successfully!");
            
            // Create statement object
            stmt = connection.createStatement();
            
            // Execute query and get result set
            String query = "SELECT * FROM Employee";
            rs = stmt.executeQuery(query);
            
            // Process and display the result set
            System.out.println("\n=== EMPLOYEE RECORDS ===");
            System.out.println("EmpID\tName\tSalary");
            System.out.println("-----------------------");
            
            while (rs.next()) {
                int empId = rs.getInt("EmpID");
                String name = rs.getString("Name");
                double salary = rs.getDouble("Salary");
                
                System.out.println(empId + "\t" + name + "\t" + salary);
            }
            
        } catch (SQLException e) {
            System.out.println("Error displaying employees: " + e.getMessage());
        } finally {
            // Close resources for this operation
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    // Part B: Product CRUD Operations with Transaction Handling
    private static void productCRUDMenu() {
        while (true) {
            System.out.println("\n=== PRODUCT CRUD OPERATIONS ===");
            System.out.println("1. Create Product");
            System.out.println("2. Read All Products");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. Back to Main Menu");
            System.out.print("Enter your choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    createProduct();
                    break;
                case 2:
                    readAllProducts();
                    break;
                case 3:
                    updateProduct();
                    break;
                case 4:
                    deleteProduct();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void createProduct() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            conn.setAutoCommit(false); // Start transaction
            
            System.out.print("Enter Product ID: ");
            int productId = scanner.nextInt();
            scanner.nextLine();
            
            System.out.print("Enter Product Name: ");
            String productName = scanner.nextLine();
            
            System.out.print("Enter Price: ");
            double price = scanner.nextDouble();
            
            System.out.print("Enter Quantity: ");
            int quantity = scanner.nextInt();
            
            String sql = "INSERT INTO Product (ProductID, ProductName, Price, Quantity) VALUES (?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, productId);
            pstmt.setString(2, productName);
            pstmt.setDouble(3, price);
            pstmt.setInt(4, quantity);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                conn.commit(); // Commit transaction
                System.out.println("Product created successfully!");
            } else {
                conn.rollback(); // Rollback transaction
                System.out.println("Failed to create product!");
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // Rollback on error
            } catch (SQLException ex) {
                System.out.println("Error during rollback: " + ex.getMessage());
            }
            System.out.println("Error creating product: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    private static void readAllProducts() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            stmt = conn.createStatement();
            
            String query = "SELECT * FROM Product";
            rs = stmt.executeQuery(query);
            
            System.out.println("\n=== ALL PRODUCTS ===");
            System.out.println("ProductID\tProductName\tPrice\tQuantity");
            System.out.println("----------------------------------------");
            
            while (rs.next()) {
                int productId = rs.getInt("ProductID");
                String productName = rs.getString("ProductName");
                double price = rs.getDouble("Price");
                int quantity = rs.getInt("Quantity");
                
                System.out.println(productId + "\t\t" + productName + "\t\t" + price + "\t" + quantity);
            }
            
        } catch (SQLException e) {
            System.out.println("Error reading products: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    private static void updateProduct() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            conn.setAutoCommit(false); // Start transaction
            
            System.out.print("Enter Product ID to update: ");
            int productId = scanner.nextInt();
            scanner.nextLine();
            
            System.out.print("Enter new Product Name: ");
            String productName = scanner.nextLine();
            
            System.out.print("Enter new Price: ");
            double price = scanner.nextDouble();
            
            System.out.print("Enter new Quantity: ");
            int quantity = scanner.nextInt();
            
            String sql = "UPDATE Product SET ProductName = ?, Price = ?, Quantity = ? WHERE ProductID = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, productName);
            pstmt.setDouble(2, price);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, productId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                conn.commit(); // Commit transaction
                System.out.println("Product updated successfully!");
            } else {
                conn.rollback(); // Rollback transaction
                System.out.println("Product not found or update failed!");
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // Rollback on error
            } catch (SQLException ex) {
                System.out.println("Error during rollback: " + ex.getMessage());
            }
            System.out.println("Error updating product: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    private static void deleteProduct() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            conn.setAutoCommit(false); // Start transaction
            
            System.out.print("Enter Product ID to delete: ");
            int productId = scanner.nextInt();
            
            String sql = "DELETE FROM Product WHERE ProductID = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, productId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                conn.commit(); // Commit transaction
                System.out.println("Product deleted successfully!");
            } else {
                conn.rollback(); // Rollback transaction
                System.out.println("Product not found or delete failed!");
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // Rollback on error
            } catch (SQLException ex) {
                System.out.println("Error during rollback: " + ex.getMessage());
            }
            System.out.println("Error deleting product: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    // Close all resources
    private static void closeResources() {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (connection != null) connection.close();
            if (scanner != null) scanner.close();
        } catch (SQLException e) {
            System.out.println("Error closing resources: " + e.getMessage());
        }
    }
}