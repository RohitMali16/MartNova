# MartNova — Smart Retail System

**Manage smarter. Grow faster.**

_(Grocery store management)_

Full-stack grocery inventory and billing application.

## Technology stack
- Java 17, Spring Boot 3.4.5 (REST API + static web server)
- Hibernate ORM 6.6.13.Final — Hibernate `Session` + HQL in DAO classes (**no Spring Data JPA**)
- MySQL 8 (database `7dec`)
- HTML, CSS, JavaScript (Fetch API), Maven

## Features
- Shop owner login page (passwords stored as BCrypt hashes), logout, 30-minute session timeout
- Product create, read, update, delete and name search
- Inventory view and low-stock alerts (quantity ≤ minimum stock)
- Billing with multiple products, total calculation and automatic stock reduction
- Sales history showing the product names on every bill
- Dashboard totals loaded from the database

---

## How to run

### 1. Prepare MySQL
Make sure MySQL is running. The database is created automatically on first start
(`createDatabaseIfNotExist=true`), but you can also create it yourself:
```sql
CREATE DATABASE IF NOT EXISTS `7dec`;
```
Tables (`products`, `sales`, `sale_items`) are created/updated automatically.
Existing data in `7dec` is kept.

### 2. Check the database credentials
All database settings are in **one** file: `src/main/resources/application.properties`
```properties
spring.datasource.url=...jdbc:mysql://localhost:3306/7dec?...
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:1234}
```
The value after the colon is the default. If your password is not `1234`, change
`1234` to your password (or set the `DB_PASSWORD` environment variable).

### 2b. Set the shop owner login (before the first run)
Also in `application.properties`:
```properties
shopease.owner.username=admin
shopease.owner.password=admin123
shopease.owner.full-name=Shop Owner
```
On startup, if the `shop_owners` table is empty, this account is created with the password
stored as a BCrypt hash. **Change the password before the first run.** Changing these values
later has no effect, because an owner already exists. To start over, run
`DELETE FROM shop_owners;` in MySQL and restart the application.

### 3. Import into Eclipse
1. Extract the ZIP.
2. **File → Import → Maven → Existing Maven Projects** → Browse to the `ShopEase` folder → Finish.
3. Right-click the project → **Maven → Update Project…** → tick **Force Update of Snapshots/Releases** → OK.
   (Eclipse needs internet access to download dependencies the first time.)
4. Make sure the project uses **JDK 17** (Project → Properties → Java Build Path / Java Compiler).

> If you previously imported the old version, **delete the old project from Eclipse first**
> (and tick "Delete project contents" only if you no longer need the old folder) so the
> old `HibernateUtil` / DevTools setup is not still on the build path.

### 4. Start the application
Right-click `src/main/java/com/shopease/ShopEaseApplication.java` → **Run As → Java Application**
(or **Run As → Spring Boot App** if you have Spring Tools installed).

Wait for `Started ShopEaseApplication` in the console.

Command line alternative: `mvn spring-boot:run`

### 5. Open in the browser
http://localhost:8080 — you are sent to the login page first. Log in with the owner account
from step 2b. Use **Log out** in the top-right corner when finished.

---

## API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/products` | List products |
| GET | `/api/products/{id}` | Get one product |
| POST | `/api/products` | Add product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| GET | `/api/products/search?name=rice` | Search by name |
| GET | `/api/products/low-stock` | List low-stock products |
| POST | `/api/sales` | Create a sale and reduce stock |
| GET | `/api/sales` | Sales history |
| GET | `/api/dashboard` | Dashboard summary |
| GET | `/api/auth/me` | Logged-in owner's name |
| POST | `/login` | Log in (form fields `username`, `password`) |
| POST | `/logout` | Log out |

All `/api/**` endpoints require login; without it they answer `401 Unauthorized`.

Sample product JSON:
```json
{ "name": "Basmati Rice", "category": "Grains", "price": 85.00, "quantity": 40, "minStock": 8 }
```
Sample sale JSON:
```json
{ "items": [ {"productId": 1, "quantity": 2}, {"productId": 2, "quantity": 1} ] }
```

---

## Important bugs fixed

1. **Root cause of `Not an entity: com.shopease.entity.Product` and
   `QueryTypeMismatchException: [Product] did not match [Product]`.**
   `spring-boot-devtools` loads application classes in its own *restart classloader*,
   while the manually built static Hibernate `SessionFactory` (`HibernateUtil`) could resolve
   the same entity classes through the normal application classloader. Hibernate therefore
   held a *different* `Product` class than the one used in `session.get(Product.class)` or
   `createQuery(..., Product.class)` — same name, different class. That's why changing HQL,
   using CriteriaBuilder or `addAnnotatedClass()` never helped.
   **Fix:** removed DevTools and the manual `HibernateUtil`; Spring Boot now builds a single
   Hibernate `SessionFactory` with the correct classloader.
2. **Two conflicting configurations.** `hibernate.cfg.xml` pointed to `shopease_db` with
   password `CHANGE_ME`, while Spring had its DataSource disabled
   (`DataSourceAutoConfiguration` excluded). **Fix:** removed `hibernate.cfg.xml`; the only
   database configuration is now `application.properties`, pointing to `7dec` / `root` / `1234`.
3. **Manual transaction handling in every DAO** (open session / begin / commit / rollback)
   replaced by Spring `@Transactional` service methods. Creating a sale (stock reduction +
   sale + items) is now one atomic transaction.
4. **Column names preserved** for the existing `7dec` tables (`minStock`, `createdAt`,
   `unitPrice`, `lineTotal`) by keeping Hibernate's standard naming strategy — Spring Boot's
   default would otherwise have switched to `min_stock` etc. and broken inserts.
5. **Deleting a product that appears in sales history** caused a foreign-key failure shown as a
   generic "Server error". It now returns a clear message ("…appears in N sale record(s).
   Set its quantity to 0 instead.") and sales history stays intact.
6. **Exception handler swallowed all errors** without logging. Unexpected errors are now logged
   to the console; bad JSON, wrong parameter types and database conflicts return clear
   400/409 messages.
7. **Sale request validation:** missing `productId`/`quantity` no longer causes a
   NullPointerException (500); it returns a 400 message.
8. **Frontend:** fast typing in the product search could display results of an older search;
   double-clicking "Complete sale" could create duplicate sales. Both fixed. All frontend API
   URLs were checked and match the backend endpoints. UI design unchanged.

## Authentication — how it works
- `security/SecurityConfig.java` — which pages are public (only the login page and its CSS/JS),
  the login/logout URLs and the 401 response for the API.
- `security/ShopOwnerService.java` — looks up the owner in MySQL when someone logs in.
- `security/DefaultOwnerSetup.java` — creates the first owner account on an empty database.
- `entity/ShopOwner.java`, `repository/ShopOwnerDAO.java` — the `shop_owners` table.
- `static/login.html`, `static/login.js` — the login page.

## Notes
- `spring.jpa.hibernate.ddl-auto=update` creates/updates tables. Do not change it to `create`
  if you want to keep existing data.
- Do not commit your real database password to a public repository.
