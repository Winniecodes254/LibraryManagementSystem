# 📚 Library Management System

A Java-based desktop application designed to simplify library operations, manage book records, register members, and track borrowing and returning activities.

## 🚀 Features

- **Book Management** – Manage library book records.
- **Member Management** – Register and manage library members.
- **Admin Management** – Manage administrator records.
- **Borrow Books** – Record book borrowing transactions.
- **Return Books** – Process book returns and update borrowing records.
- **Due Date Tracking** – Calculate book due dates using a 14-day borrowing period.
- **Activity Logs** – Keep track of important library activities.
- **Database Integration** – Store and retrieve records using MySQL.
- **Graphical User Interface** – Interact with the system through Java Swing.

## 🛠️ Technologies Used

- Java
- Java Swing
- MySQL
- JDBC
- Apache NetBeans IDE

## 🗄️ Database

The application uses MySQL with the following database:

`library_management`

Key database tables include:

- `admins`
- `books`
- `members`
- `borrow_records`
- `activity_logs`

## ⚙️ Requirements

- JDK
- MySQL Server
- Apache NetBeans IDE
- MySQL Connector/J

## 🔧 Database Configuration

Configure your database connection before running the application.

The connection settings should point to your local MySQL database:

```text
Database: library_management
Host: localhost
Port: 3306
```

Use your own database credentials. Never publish your database password or other private credentials on GitHub.

## ▶️ Running the Project

1. Clone this repository:

```bash
git clone https://github.com/Winniecodes254/LibraryManagementSystem.git
```

2. Open the project in Apache NetBeans.

3. Make sure MySQL Server is running.

4. Create or import the `library_management` database.

5. Configure the database connection.

6. Build and run the project from NetBeans.

## 📂 Project Structure

```text
LibraryManagementSystem/
├── src/
│   └── main/
│       └── java/
│           └── com/
├── pom.xml
└── README.md
```

## 👩‍💻 Author

**Winnie Achieng**

Computer Science Student | Java Developer | Software Development Enthusiast

GitHub: [Winniecodes254](https://github.com/Winniecodes254)

---

⭐ Thank you for checking out my Library Management System!