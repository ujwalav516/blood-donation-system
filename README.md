# 🩸 Smart Blood Donation System

A full-stack web application that connects blood donors, recipients, and blood banks. Built with Java Servlets, JSP, MySQL, and pure HTML/CSS.

---

## 📁 Project Structure

```
blood donation/
├── database/
│   └── schema.sql              # MySQL database schema + sample data
├── src/
│   └── com/blooddonation/
│       ├── model/               # Data models (POJOs)
│       │   ├── User.java
│       │   ├── Donor.java
│       │   ├── Recipient.java
│       │   ├── BloodRequest.java
│       │   └── Notification.java
│       ├── dao/                 # Data Access Objects (database operations)
│       │   ├── DBConnection.java
│       │   ├── UserDAO.java
│       │   ├── DonorDAO.java
│       │   ├── RecipientDAO.java
│       │   ├── RequestDAO.java
│       │   └── NotificationDAO.java
│       ├── servlet/             # Servlet controllers
│       │   ├── LoginServlet.java
│       │   ├── LogoutServlet.java
│       │   ├── RegisterServlet.java
│       │   ├── DonorServlet.java
│       │   ├── RecipientServlet.java
│       │   ├── RequestServlet.java
│       │   └── AdminServlet.java
│       └── util/                # Utility classes
│           ├── PasswordUtil.java
│           └── SessionUtil.java
└── web/
    ├── WEB-INF/
    │   └── web.xml              # Deployment descriptor
    ├── css/
    │   └── style.css            # Main stylesheet
    ├── js/
    │   └── validation.js        # Client-side validation
    ├── index.html               # Home page
    ├── login.html               # Login page
    ├── register.html            # Registration page
    ├── error.html               # Error page
    ├── donor-dashboard.jsp      # Donor dashboard
    ├── recipient-dashboard.jsp  # Recipient dashboard
    └── admin-dashboard.jsp      # Admin dashboard
```

---

## 🛠️ Prerequisites

1. **Java JDK 8+** - [Download](https://www.oracle.com/java/technologies/downloads/)
2. **Apache Tomcat 9+** - [Download](https://tomcat.apache.org/download-90.cgi)
3. **MySQL 8.0+** - [Download](https://dev.mysql.com/downloads/mysql/)
4. **MySQL Connector/J** - [Download](https://dev.mysql.com/downloads/connector/j/)

---

## 🚀 Deployment Instructions

### Step 1: Set Up MySQL Database

```bash
# Login to MySQL
mysql -u root -p

# Run the schema file
source /path/to/blood donation/database/schema.sql
```

This creates the `smart_blood_donation` database with all tables and sample data.

### Step 2: Configure Database Connection

Edit `src/com/blooddonation/dao/DBConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/smart_blood_donation";
private static final String USER = "root";       // Your MySQL username
private static final String PASSWORD = "root";   // Your MySQL password
```

### Step 3: Set Up Tomcat Project

1. Create a new folder in Tomcat's `webapps/` directory:
   ```
   webapps/BloodDonation/
   ```

2. Copy the `web/` contents to the webapp root:
   ```
   webapps/BloodDonation/
   ├── WEB-INF/
   │   ├── web.xml
   │   ├── classes/          (compiled .class files go here)
   │   └── lib/              (JAR dependencies go here)
   ├── css/
   ├── js/
   ├── index.html
   ├── login.html
   ├── register.html
   ├── error.html
   ├── donor-dashboard.jsp
   ├── recipient-dashboard.jsp
   └── admin-dashboard.jsp
   ```

3. Place `mysql-connector-j-x.x.x.jar` in `WEB-INF/lib/`

4. Compile and place Java classes:
   ```bash
   # From the project root directory
   javac -cp "path/to/tomcat/lib/servlet-api.jar;path/to/mysql-connector-j.jar" -d web/WEB-INF/classes src/com/blooddonation/**/*.java
   ```

### Step 4: Start Tomcat

```bash
# Windows
cd %CATALINA_HOME%/bin
startup.bat

# Linux/Mac
cd $CATALINA_HOME/bin
./startup.sh
```

### Step 5: Access the Application

Open your browser and navigate to:
```
http://localhost:8080/BloodDonation/
```

---

## 👤 Default Login Credentials

| Role      | Email                      | Password    |
|-----------|----------------------------|-------------|
| Admin     | admin@blooddonation.com    | admin123    |
| Donor     | rahul@example.com          | password123 |
| Donor     | priya@example.com          | password123 |
| Recipient | sneha@example.com          | password123 |

---

## ✨ Features

- **User Registration & Authentication** with SHA-256 password hashing
- **Role-based dashboards** (Admin, Donor, Recipient)
- **Donor search** by blood group and location
- **Blood request system** with status tracking
- **Admin panel** with statistics and user management
- **Notification system** for dashboard alerts
- **Responsive design** for mobile and desktop
- **Session management** with timeout handling
- **Form validation** (client-side and server-side)

---

## 🔐 Security Features

- SHA-256 password hashing (no plain-text storage)
- Server-side input validation
- Session-based authentication with role checks
- Prepared statements (SQL injection prevention)
- Session timeout (30 minutes)

---

## 📝 Tech Stack

| Layer     | Technology              |
|-----------|-------------------------|
| Frontend  | HTML5, CSS3, JavaScript |
| Backend   | Java Servlets, JSP      |
| Database  | MySQL 8.0               |
| Server    | Apache Tomcat 9+        |
| JDBC      | MySQL Connector/J       |
