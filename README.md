
#  MartNova – Smart Retail System

**Manage smarter. Grow faster.**

MartNova is a web-based application designed to simplify everyday grocery-store operations. It helps a shop owner manage products, monitor inventory, generate bills and track sales from one place.

## 🎥 Demo Video

Watch the complete project demonstration here:

**Drive link** : https://drive.google.com/file/d/1a7APMYGo1UcpWviYVlBEWagcCTlrhlrH/view?usp=sharing

## 📌 Problem Statement

Many small retail stores maintain product details, stock quantities and sales records manually using notebooks or spreadsheets. This can lead to calculation errors, outdated stock information, time-consuming billing and difficulty tracking previous sales.

MartNova provides a centralized system to organize these activities, reduce repetitive manual work and make daily store operations easier.

## ✨ Features

- 🔐 **Owner Login:** Secure login and logout for the shop owner.
- 📦 **Product Management:** Add, view, update, search and delete products.
- 📊 **Inventory Monitoring:** View available quantities and identify low-stock products.
- 🧾 **Billing:** Create bills for multiple products with automatic total calculation.
- 🔄 **Automatic Stock Update:** Reduce product quantities after a successful sale.
- 📜 **Sales History:** View previous sales and their details.
- 📈 **Dashboard:** View product count, today's sales, low-stock count and total sales count.

## 🎯 Problems MartNova Helps Resolve

| Problem | MartNova solution |
|---|---|
| Product details are scattered across notebooks or files. | Keeps product information in one database. |
| Manual stock tracking can become inaccurate. | Updates stock automatically after sales. |
| Low-stock products may go unnoticed. | Highlights products at or below their minimum stock level. |
| Manual bill calculations take time and can cause errors. | Calculates item totals and the final bill automatically. |
| Previous sales are difficult to track. | Stores sales records and their item details. |
| Store performance is not easy to review. | Displays key sales and inventory figures on the dashboard. |

## 🛠️ Technology Stack

| Technology | Usage |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Backend application and REST APIs |
| Spring Security | Owner authentication and session management |
| Hibernate ORM | Database operations |
| MySQL | Data storage |
| HTML5 | Frontend structure |
| CSS3 | Frontend styling |
| JavaScript | Frontend interactions and API communication |
| Maven | Build and dependency management |

## 🏗️ Project Architecture

MartNova follows a layered architecture to keep the application organized, maintainable, and easy to understand.

```text
MartNova/
│
├── src/
│   └── main/
│       ├── java/com/shopease/
│       │   │
│       │   ├── controller/
│       │   │   ├── AuthController.java
│       │   │   ├── ProductController.java
│       │   │   ├── SaleController.java
│       │   │   ├── DashboardController.java
│       │   │   └── ApiExceptionHandler.java
│       │   │
│       │   ├── entity/
│       │   │   ├── Product.java
│       │   │   ├── Sale.java
│       │   │   ├── SaleItem.java
│       │   │   └── ShopOwner.java
│       │   │
│       │   ├── repository/
│       │   │   ├── ProductDAO.java
│       │   │   ├── SaleDAO.java
│       │   │   └── ShopOwnerDAO.java
│       │   │
│       │   ├── service/
│       │   │   ├── ProductService.java
│       │   │   └── SaleService.java
│       │   │
│       │   ├── security/
│       │   │   ├── SecurityConfig.java
│       │   │   ├── ShopOwnerService.java
│       │   │   └── DefaultOwnerSetup.java
│       │   │
│       │   └── ShopEaseApplication.java
│       │
│       └── resources/
│           ├── static/
│           │   ├── index.html
│           │   ├── login.html
│           │   ├── style.css
│           │   ├── script.js
│           │   └── login.js
│           │
│           └── application.properties
│
├── pom.xml
├── README.md
└── .gitignore
```

### Architecture Overview

- **Controller Layer:** Handles HTTP requests and REST API operations.
- **Service Layer:** Contains business logic for products, inventory, and sales.
- **Repository Layer:** Handles database operations using Hibernate.
- **Entity Layer:** Defines database entities such as Product, Sale, SaleItem, and ShopOwner.
- **Security Layer:** Manages authentication, password encryption, and application access.
- **Frontend Layer:** Provides the user interface using HTML, CSS, and JavaScript.

## ⚙️ Setup and Run

### Prerequisites

- JDK 17
- MySQL 8
- Maven
- IDE such as Eclipse or IntelliJ IDEA

### 1. Create the database

Start MySQL and run:

```sql
CREATE DATABASE IF NOT EXISTS `8dec`;
```

### 2. Configure database credentials

Open `src/main/resources/application.properties` and update the MySQL username and password:

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/db_name?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:YOUR_PASS}
```

Use your own local MySQL credentials. You can also provide `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` as environment variables.

### 3. Configure the owner account

The default development settings are:

```properties
shopease.owner.username=xyz
shopease.owner.password=xyx11
shopease.owner.full-name=Shop Owner
```

Change the default password before using the application beyond local testing. The initial owner is created when the `shop_owners` table is empty.

### 4. Import into Eclipse
1. Extract the ZIP.
2. **File → Import → Maven → Existing Maven Projects** → Browse to the `ShopEase` folder → Finish.
3. Right-click the project → **Maven → Update Project…** → tick **Force Update of Snapshots/Releases** → OK.
   (Eclipse needs internet access to download dependencies the first time.)
4. Make sure the project uses **JDK 17** (Project → Properties → Java Build Path / Java Compiler).

> If you previously imported the old version, **delete the old project from Eclipse first**
> (and tick "Delete project contents" only if you no longer need the old folder) so the
> old `HibernateUtil` / DevTools setup is not still on the build path.

### 5. Start the application
Right-click `src/main/java/com/shopease/ShopEaseApplication.java` → **Run As → Java Application**
(or **Run As → Spring Boot App** if you have Spring Tools installed).

Wait for `Started ShopEaseApplication` in the console.

Command line alternative: `mvn spring-boot:run`

### 6. Open in the browser
http://localhost:8080 — you are sent to the login page first. Log in with the owner account
from step 2b. Use **Log out** in the top-right corner when finished.

---
## 🔗 Main API Endpoints

All `/api/**` endpoints require an authenticated session.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get a product by ID |
| POST | `/api/products` | Add a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |
| GET | `/api/products/search?name=rice` | Search products by name |
| GET | `/api/products/low-stock` | Get low-stock products |
| POST | `/api/sales` | Create a sale |
| GET | `/api/sales` | Get sales history |
| GET | `/api/dashboard` | Get dashboard summary |

---
**🚀 Future Improvements**
- Product Returns and Refunds: Allow shop owners to process returned products, calculate refund amounts, and update stock automatically.
- Multiple Payment Methods: Support cash, UPI, debit cards, and credit cards while recording the payment method for each transaction.
- Discount and Coupon Management: Apply percentage-based or fixed discounts to bills and support promotional coupon codes.
- Automated Database Backup: Schedule regular database backups and provide an option to restore data when required.
- Email and SMS Notifications: Send digital bills and important transaction notifications to customers.
- Profit Margin Analysis: Calculate product-wise profit by comparing purchase prices with selling prices.
- Bill Cancellation: Allow authorized users to cancel incorrect transactions while maintaining accurate inventory records.
- Scanner : Barcode scanning to add products to a bill faster.
- Integration Testing : Automated tests (e.g. supertest + a test database) for the bill transaction.

---

## 📌 Project Details

- **Project Name:** MartNova
- **Project Type:** Full-Stack Web Application
- **Domain:** Grocery and Retail
- **Tagline:** *Manage smarter. Grow faster.*
