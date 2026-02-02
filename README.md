# WomenShop Project

ESILV 2025/2026 - Advanced Object Oriented Programming
**Authors**: Nada NAHLE (Student Name 1 & Student Name 2)

## Description
WomenShop is a desktop stock management application built with **JavaFX** and **MySQL**. It follows the **MVC** (Model-View-Controller) and **DAO** (Data Access Object) design patterns.

The application allows a store manager to:
- Manage stock for Clothing, Shoes, and Accessories.
- Filter and sort products.
- Handle sales and purchases, automatically updating capital and stock.
- Apply and manage discounts.
- View real-time financial statistics (Capital, Revenue, Cost).

## Prerequisites
- **Java JDK 21** or higher.
- **MySQL Server** running on `localhost:3306`.
- **Maven** (bundled `mvnw` is included).

## Database Setup
The application is designed to automatically create the `womenshop` database and necessary tables if they do not exist.
Ensure your MySQL user is `root` with no password, or update `src/main/java/com/example/projectwomenshop/dao/DBConnection.java` with your credentials.

A manual SQL script is also available at:
`src/main/resources/database/schema.sql`

## How to Run
1. Open a terminal in the project root.
2. Run the application using Maven:
   ```bash
   ./mvnw clean javafx:run
   ```

## Features Demonstrated
1. **Class Design**: Abstract `Product` class with `Clothing`, `Shoes`, `Accessory` subclasses.
2. **Persistence**: all data is stored in MySQL.
3. **Stock Management**: Purchase adds to stock/cost; Sales reduce stock/add to revenue.
4. **Validation**: Prevents negative prices, insufficient stock sales, and invalid sizes.
5. **Statistics**: Real-time updates of Capital and Revenue.

## Architecture
- **Model**: `Product`, `Clothing`, `Shoes`, `Accessory`, `Financials`.
- **View**: `main-view.fxml` (JavaFX).
- **Controller**: `MainController.java` handles UI logic.
- **DAO**: `ProductDAO`, `FinancialsDAO` handle database operations.
