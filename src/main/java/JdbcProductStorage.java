

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class JdbcProductStorage implements ProductStorage {

    private String url;
    private String username;
    private String password;

    public JdbcProductStorage() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
            url = props.getProperty("db.url");
            username = props.getProperty("db.username");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            System.out.println("Could not read db.properties");
            e.printStackTrace();
        }
    }
    @Override
    public void addProduct(Product product) throws DuplicateProductException {
        String sql = "INSERT INTO products(id, name, price, stock) VALUES (?, ?, ?, ?)";
        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, product.getId());
            preparedStatement.setString(2, product.getName());
            preparedStatement.setDouble(3, product.getPrice());
            preparedStatement.setInt(4, product.getQuantity());
            preparedStatement.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateProductException("main.java.Product already exists");
        } catch (SQLException e) {
            System.out.println("Error saving to database");
            e.printStackTrace();
        }
    }

    @Override
    public void updateProduct(Product updatedProduct) throws ProductNotFoundException {
        String sql = "UPDATE products SET name = ?, price = ?, stock = ? WHERE id = ?";
        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, updatedProduct.getName());
            preparedStatement.setDouble(2, updatedProduct.getPrice());
            preparedStatement.setInt(3, updatedProduct.getQuantity());
            preparedStatement.setInt(4, updatedProduct.getId());
            int rowAffected = preparedStatement.executeUpdate();
            if (rowAffected == 0) {
                throw new ProductNotFoundException("main.java.Product not found");
            }
        } catch (SQLException e) {
            System.out.println("Error updating database");
            e.printStackTrace();
        }
    }

    @Override
    public void deleteProduct(int id) throws ProductNotFoundException {
        String sql = "DELETE FROM products WHERE id = ?";
        try(
                Connection connection = DriverManager.getConnection(url,username,password);
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
                ) {
            preparedStatement.setInt(1,id);
            int rowAffected = preparedStatement.executeUpdate();
            if (rowAffected == 0) {
                throw new ProductNotFoundException("main.java.Product not found");
            }

        } catch (SQLException e) {
            System.out.println("Error deleting database");
            e.printStackTrace();
        }
    }

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, price, stock FROM products";
        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                products.add(maprow(resultSet));
            }
        } catch (SQLException e) {
            System.out.println("Error reading from database");
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public List<Product> getProductsByName(String name) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, price, stock FROM products WHERE name LIKE ?";
        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, "%" + name + "%");
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(maprow(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error reading from database");
            e.printStackTrace();
        }
        return products;
    }

    @Override
    public Product getProduct(int id) throws ProductNotFoundException {
        String sql = "SELECT id, name, price, stock FROM products WHERE id = ?";
        try (
                Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return maprow(resultSet);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error reading from database");
            e.printStackTrace();
        }
        throw new ProductNotFoundException("main.java.Product not found");
    }

    private Product maprow(ResultSet resultSet) throws SQLException {
        return new Product(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getDouble("price"),
                resultSet.getInt("stock"));
    }
}