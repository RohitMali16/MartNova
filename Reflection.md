# Reflection

## 1. What Was the Hardest?

The most challenging part of developing **MartNova – Smart Retail System** was implementing the billing process and maintaining accurate inventory records. Creating a bill involves several steps, such as checking product availability, calculating the total amount, saving sale details and updating product quantities.

For example, if a customer wants to purchase 5 units of a product but only 3 are available, the system must reject the sale and display an appropriate error message. I implemented these checks on the backend and used Spring's `@Transactional` annotation to handle the sale and stock updates as a single transaction. Another challenge was connecting the frontend with REST APIs and handling invalid user inputs.

## 2. What Would I Improve With More Time?

With more time, I would improve inventory handling by adding proper locking to prevent incorrect stock updates when multiple sales happen simultaneously. I would also add automated tests for billing, pagination for large product lists, date-wise sales reports and printable invoices. Additionally, I would improve the dashboard with graphical sales information and introduce separate roles for multiple staff members.

Overall, this project helped me understand how to build a practical full-stack application and handle real-world business operations.
