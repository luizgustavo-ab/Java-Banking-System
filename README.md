# Java Banking System

A desktop banking management system built with **Java**, **JavaFX**, **MySQL** and **Maven**.

This project was created to practice backend development, relational database design, object-oriented programming and desktop application structure. The goal is to simulate core banking operations such as account management, client registration, deposits, withdrawals and transaction tracking while keeping the code organized and maintainable.

> Status: In development

---

## Overview

The Java Banking System is a banking-domain application focused on learning and applying real backend concepts in a structured Java project.

The system is designed around common banking entities such as users, clients, agencies, accounts and transactions. It uses a relational database to persist data and Java classes to represent the business domain.

This project is part of my portfolio as a junior backend developer and demonstrates my experience with:

* Java application development
* Object-oriented programming
* Relational database modeling
* MySQL persistence
* JavaFX desktop interfaces
* Maven project structure
* Git and GitHub version control

---

## Technologies Used

* **Java**
* **JavaFX**
* **MySQL**
* **Maven**
* **JDBC**
* **FXML**
* **CSS**
* **Git/GitHub**

---

## Main Features

Planned and partially implemented features include:

* Client registration
* User/account management
* Checking account and savings account structure
* Account creation
* Deposit operations
* Withdrawal operations
* Transaction records
* Relational database persistence
* JavaFX graphical interface
* Form validation
* Organized domain classes
* Database-focused architecture

---

## Project Goals

The main goals of this project are:

* Build a complete Java desktop application connected to a relational database
* Practice clean object-oriented design using domain classes
* Model a banking system with realistic entities and relationships
* Apply SQL and MySQL in a practical backend project
* Improve code organization, maintainability and separation of responsibilities
* Create a portfolio project that demonstrates backend development skills

---

## Domain Model

The project is structured around banking entities such as:

* **User**
* **Client**
* **Employee**
* **Address**
* **Agency**
* **Account**
* **Savings Account**
* **Checking Account**
* **Transaction**
* **Audit**
* **Report**

The database model is designed to separate general account information from specific account types, making the structure easier to maintain and extend.

Example:

* `conta` stores shared account data
* `conta_poupanca` stores savings-account-specific data
* `conta_corrente` stores checking-account-specific data
* `transacao` stores account operations such as deposits and withdrawals

---

## Project Structure

```text
Java-Banking-System/
├── src/
│   └── main/
│       ├── java/
│       │   └── application source code
│       ├── resources/
│       │   └── FXML, CSS and application resources
├── pom.xml
└── README.md
```

The project uses Maven to manage dependencies and keep the application structure organized.

---

## What I Practiced

While building this project, I practiced:

* Creating Java classes based on real business entities
* Using inheritance and encapsulation in a banking domain
* Designing relational database tables
* Connecting Java with MySQL
* Organizing project files with Maven
* Building JavaFX screens and resources
* Handling application errors and debugging
* Thinking about data consistency and transaction history
* Writing cleaner and more maintainable code

---

## Database Design

The project uses MySQL as the relational database.

The planned database includes tables such as:

* `usuario`
* `cliente`
* `funcionario`
* `endereco`
* `agencia`
* `conta`
* `conta_poupanca`
* `conta_corrente`
* `transacao`
* `auditoria`
* `relatorio`

This structure allows the project to represent users, clients, different account types and account operations in a normalized way.

---

## How to Run the Project

### Requirements

Before running the project, make sure you have installed:

* Java JDK
* Maven
* MySQL Server
* MySQL Connector/J dependency through Maven
* An IDE such as IntelliJ IDEA, Eclipse or VS Code

---

### 1. Clone the repository

```bash
git clone https://github.com/luizgustavo-ab/Java-Banking-System.git
```

```bash
cd Java-Banking-System
```

---

### 2. Configure the database

Create a MySQL database for the project:

```sql
CREATE DATABASE java_banking_system;
```

Then configure the database connection in the project according to your local MySQL credentials.

Example values:

```text
Database: java_banking_system
User: root
Password: your_password
Host: localhost
Port: 3306
```

---

### 3. Install dependencies

Maven will automatically download the required dependencies from the `pom.xml`.

You can force Maven to update dependencies with:

```bash
mvn clean install
```

---

### 4. Run the application

You can run the project directly from your IDE.

Recommended:

1. Open the project in IntelliJ IDEA
2. Wait for Maven to load the dependencies
3. Configure the correct JDK
4. Run the main application class

---

## Current Development Status

This project is still being developed. The current focus is on:

* Improving the Java domain classes
* Completing the account creation flow
* Connecting account data to MySQL
* Building the JavaFX interface
* Improving validation and error handling
* Organizing the project for better readability

---

## Future Improvements

Planned improvements include:

* Complete login system
* Full CRUD for clients and accounts
* Transaction history screen
* Better form validation
* Improved JavaFX interface
* Password hashing
* Role-based access for clients and employees
* Unit tests
* Better exception handling
* SQL script for automatic database creation
* Screenshots and demo GIFs
* Deployment/package instructions

---

## Screenshots

Screenshots will be added as the JavaFX interface evolves.

---

## Why This Project Matters

This project represents my transition into backend development by combining programming, databases and application architecture in one practical system.

Instead of only practicing isolated exercises, this project focuses on building a more realistic application with multiple entities, persistence, business rules and interface structure.

It demonstrates my ability to learn independently, structure a project, work with backend concepts and improve the application step by step.

---

## Author

**Luiz Gustavo Alves Barros**

* GitHub: [luizgustavo-ab](https://github.com/luizgustavo-ab)
* LinkedIn: [lgabarros-dev](https://www.linkedin.com/in/lgabarros-dev/)
* Email: [luizgustavoalvesbarros@gmail.com](mailto:luizgustavoalvesbarros@gmail.com)

---

## License

This project is currently for educational and portfolio purposes.
