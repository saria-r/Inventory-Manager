# Inventory Manager

A desktop app for managing inventory and production in a small factory. It's written in Java 17 with Swing and uses the [FlatLaf](https://www.formdev.com/flatlaf/) dark theme. All data is stored in plain CSV and text files, so no database is needed.

## Screenshots

<p align="center">
  <img src="screenshots/login.png" alt="Login window" width="380">
</p>

**Supervisor: inventory**
![Supervisor inventory tab with raw materials table and Add Product dialog](screenshots/supervisor-inventory.png)

**Supervisor: production tasks**
![Supervisor tasks tab showing tasks in different statuses](screenshots/supervisor-tasks.png)

**Manager: production lines**
![Manager dashboard with production lines and their efficiency](screenshots/manager-lines.png)

## Features

The app has two roles. Each one gets its own window after logging in.

**Supervisor**
- **Inventory**: add, edit, delete and search raw materials and products. Products are defined by the materials they need.
- **Tasks**: create and cancel production tasks for a customer on a chosen production line.
- **Production**: see tasks by line or by product, and which products each line makes.
- **Reports**: create inventory, production, material usage and most-requested-product reports.
- **Manager Notes**: read notes left by the manager.

**Manager**
- **Production Lines**: add, delete and change the status of lines (`ACTIVE`, `STOPPED`, `MAINTENANCE`), and write notes for supervisors.
- **Reports**: daily inventory, weekly production, efficiency and performance reports.

**How production works:** each task runs on its own thread and makes units step by step, using up the materials it needs. If there isn't enough material, the task waits (`WAITING`). A background checker restarts it once stock is available.

## Requirements

- JDK 17 or newer
- Maven 3.x

## Getting Started

```bash
git clone https://github.com/saria-r/Inventory-Manager.git
cd Inventory-Manager
mvn compile exec:java
```

You can also open the project in NetBeans or IntelliJ IDEA and run `com.mycompany.inventory17.Inventory17`.

> **Note:** the app reads and writes files in `data/` using paths relative to the folder it's started from. Always run it from the project root.

### Demo accounts

| Username     | Password   | Role       |
|--------------|------------|------------|
| `admin`      | `admin123` | Manager    |
| `supervisor` | `super123` | Supervisor |

Accounts are stored in `data/users.csv` in this format: `username,password,ROLE`. Passwords are saved as plain text, so this is for learning and demos only.

## Data Files

| File                | Format                                                           |
|---------------------|------------------------------------------------------------------|
| `data/items.csv`    | `name,category,price,quantity,minQuantity`                       |
| `data/products.csv` | `name,material:qty;material:qty,...`                             |
| `data/lines.csv`    | `name,status,id,totalTasks,completedTasks,efficiency`            |
| `data/tasks.csv`    | `id,product,quantity,client,status,date,line,progress`           |
| `data/notes.txt`    | Manager notes                                                    |
| `data/error.txt`    | Error log                                                        |
| `data/reports/`     | Generated reports (`<type>_<date>.txt`)                          |

## Project Structure

```
src/main/java/com/mycompany/inventory17/
├── Inventory17.java      # Entry point (sets the FlatLaf dark theme)
├── enums/                # LineStatus, TaskStatus, UserRole
├── exceptions/           # InventoryException
├── fileio/               # FileHandler: CSV/text persistence
├── gui/                  # LoginFrame, ManagerFrame, SupervisorFrame
├── manager/              # InventoryManager, ProductionManager
└── model/                # Item, Product, ProductLine, Task
```
