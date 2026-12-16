# Supermarket Stock Management System (Console + JDBC + MySQL)

A complete, menu-driven, console-based Supermarket Stock Management System built with Core Java, JDBC (`PreparedStatement`), and MySQL.

## Project Structure

- `src/com/supermarket/Main.java` – Application entry point (`Login`, `Sign Up`, `Exit`).
- `src/com/supermarket/DBConnection.java` – JDBC connection manager (`DB_URL`/`DB_USER`/`DB_PASSWORD` env vars, `db.properties`, or defaults).
- `src/com/supermarket/Signup.java` – Public `STAFF` registration with input validation, duplicate username check, and PBKDF2 password hashing.
- `src/com/supermarket/Login.java` – JDBC authentication and role-based routing (`ADMIN` vs `STAFF`).
- `src/com/supermarket/Home.java` – Staff Home Menu (`View Products`, `Search Product`, `Check Stock Availability`, `View Low Stock Products`, `Logout`, `Exit`).
- `src/com/supermarket/Admin.java` – Admin Dashboard (full CRUD on products, stock updates, low/out-of-stock reports, view all registered users).
- `src/com/supermarket/ProductDAO.java` – Shared JDBC queries and table formatting for `products`.
- `src/com/supermarket/Product.java` – Product model class.
- `src/com/supermarket/User.java` – User model class.
- `src/com/supermarket/PasswordUtil.java` – Salted `PBKDF2WithHmacSHA256` hashing and constant-time verification.
- `src/com/supermarket/InputUtil.java` – Safe `Scanner` input validation helpers.
- `sql/supermarket_db.sql` – MySQL database, tables, sample products, and default admin/staff seed accounts.

## Database Setup

1. Start your MySQL server.
2. Run the SQL script to create `supermarket_stock_db`, tables (`users`, `products`), and sample seed data:
   ```sql
   SOURCE sql/supermarket_db.sql;
   ```
   Or via CLI:
   ```bash
   mysql -u root -p < sql/supermarket_db.sql
   ```
3. Default seeded accounts (change passwords in production):
   - **Admin**: username `admin`, password `admin123`
   - **Staff**: username `staff`, password `staff123`

## Configure MySQL Credentials

Copy `db.properties.example` to `db.properties` in the project root and update `db.password`, or set environment variables `DB_URL`, `DB_USER`, and `DB_PASSWORD`.

## Compile and Run

1. Download **MySQL Connector/J** (`mysql-connector-j-<version>.jar`) and place it in `lib/`.
2. Compile:
   ```powershell
   mkdir out -Force
   javac -d out src\com\supermarket\*.java
   ```
3. Run (Windows PowerShell):
   ```powershell
   java -cp "out;lib\*" com.supermarket.Main
   ```
   (On Linux/macOS, use `:` instead of `;`: `java -cp "out:lib/*" com.supermarket.Main`.)
