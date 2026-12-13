# FreshMart Grocery Delivery System

## Project Overview

The FreshMart Grocery Delivery System is a Java-based desktop application developed using Java Swing. It is designed to support grocery store operations by managing customers, products, inventory, delivery orders, order history, and invoice generation.

The system provides a graphical user interface (GUI) that allows users to manage grocery delivery activities through a simple desktop application.

## Main Features

- Customer registration and management
- Product and inventory management
- Product browsing and searching
- Product category filtering
- Delivery order creation
- Order history management
- Order cancellation
- Automatic stock updates
- Invoice generation and bill calculation

## Technologies Used

- Java 21
- Java Swing
- Maven
- JUnit 5
- IntelliJ IDEA

## Design Patterns Implemented

The application demonstrates five object-oriented design patterns:

1. **Builder Pattern** – Simplifies the creation and validation of delivery orders.
2. **Observer Pattern** – Handles order status change notifications through console output.
3. **Strategy Pattern** – Supports category-based pricing calculations.
4. **State Pattern** – Manages delivery order lifecycle transitions.
5. **Decorator Pattern** – Builds invoice calculations using product totals, discounts, delivery fees, and taxes.

## Project Structure

```text
FreshMart/
├── src/
│   ├── main/
│   │   └── java/com/freshmart/
│   │       ├── app/
│   │       ├── builder/
│   │       ├── decorator/
│   │       ├── enums/
│   │       ├── model/
│   │       ├── observer/
│   │       ├── repository/
│   │       ├── service/
│   │       ├── state/
│   │       ├── strategy/
│   │       └── ui/
│   └── test/
│       └── java/com/freshmart/
├── pom.xml
├── README.md
└── .gitignore
```

## System Requirements

- Java Development Kit (JDK) 21
- Apache Maven
- Operating System capable of running Java Swing applications

## How to Run the Application

1. Clone the repository:

```bash
git clone https://github.com/drixpoll/FreshMart-Delivery-System.git
```

2. Navigate to the project directory:

```bash
cd FreshMart-Delivery-System
```

3. Compile the project:

```bash
mvn clean compile
```

4. Run the application:

```bash
mvn exec:java -Dexec.mainClass="com.freshmart.app.ID2703125_FreshMartApplication"
```

## Running Tests

Execute the automated test suite using:

```bash
mvn test
```

## Data Storage

The current implementation uses in-memory data storage. Application records are not permanently retained after the application is closed.

## Academic Project

Developed as part of the Programming III – Coursework 2 assessment.

**Student ID:** 2703125
