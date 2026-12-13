# Blood Bank Management System

A desktop-based **Blood Bank Management System** developed using Java Swing and MySQL. The application provides a graphical interface for managing blood bank operations and maintaining related records.

## About the Project

The Blood Bank Management System is designed to organize and simplify blood bank record management through a user-friendly desktop application.

It uses Java Swing for the graphical user interface and MySQL for database management.

## Features

- Login interface
- Dashboard for accessing application modules
- Donor management
- Patient management
- Blood stock management
- Donation management
- Blood request management

## Technologies Used

- **Programming Language:** Java
- **GUI:** Java Swing
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **IDE:** VS Code
- **Driver:** MySQL Connector/J

## Project Structure

```text
Blood-Bank-Management-System/
│
├── LoginPage.java
├── MainDashboard.java
├── HomePanel.java
├── DonorPanel.java
├── PatientPanel.java
├── DonationPanel.java
├── RequestPanel.java
├── AnalyticsPanel.java
├── DBConnection.java
├── Debug.java
├── testDB.java
│
├── images/
│
├── lib/
│   └── MySQL Connector JAR
│
└── README.md
```

## Database

- Database: `bloodbank`
- Tables:
  - donor
  - patient
  - blood_stock
  - donation
  - request

## How to Run

1. Clone this repository:

   ```bash
   git clone https://github.com/varshaj711/Blood-Bank-Management-System.git
   ```

2. Open the project in VS Code or a Java IDE.

3. Install and start MySQL Server.

4. Create the `bloodbank` database and configure the required tables.

5. Update the database connection settings in `DBConnection.java` with your local MySQL credentials.

6. Add the MySQL Connector/J JAR from the `lib` folder to the project's classpath.

7. Run `LoginPage.java` to start the application.

## Learning Outcomes

- Java Swing GUI development
- JDBC connectivity
- MySQL database integration
- Object-oriented programming
- Building a database-driven desktop application

---

**Developed by Varsha J**


