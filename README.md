# main.java.Product Manager

A console Java app to manage products, stored in MySQL using JDBC.

## What it does
- Show all products
- Search products by name or id
- Add, update and delete products
- Switch storage (MySQL, file or in-memory) through the main.java.ProductStorage interface

## Setup
1. In MySQL, use a database called `shop` with a `products` table
   (id, name, price, stock).
2. Create a file called `db.properties` in the project folder:

   db.url=jdbc:mysql://localhost:3306/shop
   db.username=your_username
   db.password=your_password

3. Add the MySQL Connector/J library and run `main.java.Main`.

## Built with
Java, JDBC, MySQL