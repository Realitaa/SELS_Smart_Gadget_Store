# AGENTS.md

## Project Overview

Project Name:

SELS - Smart Gadget Store

Course:

Pemrograman Berorientasi Objek (Java)

Project Type:

Individual Final Project (UAS)

Purpose:

Build a console-based backend management system for a gadget retail business while demonstrating all required Java OOP concepts, JDBC integration, file logging, Singleton Pattern, and Multithreading.

---

## Environment

### Operating System

Linux (Ubuntu)

### Java

```bash
java --version

openjdk 25.0.3
```

Satisfy modern Java feature.

### Database

PostgreSQL

### VS Code Extension

Language Support for Java(TM) by Red Hat

### JDBC Driver

PostgreSQL JDBC Driver (.jar) inside lib folder

VSCode Extension can automatically detect JDBC drivers from this folder.

### Build System

No Maven

No Gradle

Using code runner from extension to run the code. Ask the user if you want to run the code.

---

## Architecture

Use Layered Architecture.

```text
Main (Bootstrap)
 │
 ▼
Presentation Layer (UI Menus)
 │
 ▼
Service Layer
 │
 ▼
DAO Layer
 │
 ▼
PostgreSQL Database
```

Responsibilities:

### Main Layer

Handles:

* Application bootstrap only
* Instantiates MainMenu and calls start()

Must NOT contain:

* SQL queries
* Database logic
* Business rules
* Menu navigation
* User input

---

### Presentation Layer (UI)

Package: `ui`

Handles:

* Displaying menus
* Reading user input
* Formatting and printing output
* Managing sub-menu lifecycle

Classes:

* `BaseMenu` — abstract base with shared input helpers
* `MainMenu` — top-level navigation, composes sub-menus
* `ProductMenu` — product CRUD interactions
* `CustomerMenu` — customer CRUD interactions
* `TransactionMenu` — sale recording interactions
* `LiveReportView` — on-demand report view (starts/stops ReportGeneratorThread)

Must NOT contain:

* SQL queries
* Business rules
* Direct DAO calls

---

### Service Layer

Handles:

* Validation
* Business rules
* Application workflows

Examples:

* Product creation rules
* Price validation
* Transaction calculation

---

### DAO Layer

Handles:

* CRUD operations
* JDBC
* SQL statements

Must NOT contain:

* Console output
* Business rules

---

## Package Structure

```text
com.reza.sels

ui
├── BaseMenu (abstract)
├── MainMenu
├── ProductMenu
├── CustomerMenu
├── TransactionMenu
└── LiveReportView

model
├── product
│   ├── Sellable
│   ├── Product
│   ├── PhysicalProduct
│   └── DigitalProduct
│
├── customer
│   └── Customer
│
└── transaction
    ├── Transaction
    └── TransactionItem

dao
├── ProductDAO
├── CustomerDAO
└── TransactionDAO

service
├── ProductService
├── CustomerService
└── TransactionService

database
├── DatabaseConnection

logger
├── SystemLogger

thread
├── ReportGeneratorThread

exception
├── ValidationException
├── ProductNotFoundException
├── CustomerNotFoundException
└── InsufficientStockException

Main
```

---

## Domain Model

### Product Hierarchy

```text
Sellable (Interface)

        ▲

Product (Abstract Sealed)
│
├── PhysicalProduct
│
└── DigitalProduct
```

---

## OOP Requirements

### Encapsulation

All fields must be private.

Example:

```java
private String name;
private double price;
```

Validation must be performed inside setters.

Example:

* Product name cannot be empty
* Price cannot be negative

---

### Inheritance

Use Product hierarchy.

Avoid duplicated fields.

---

### Abstraction

Use:

* Interface
* Abstract class

Examples:

```java
Sellable
Product
```

---

### Sealed Class

Use Java sealed hierarchy.

---

### Polymorphism

Must demonstrate:

#### Overriding

Example:

```java
calculateAdditionalCost()
```

implemented differently by subclasses.

#### Overloading

Example:

```java
searchProduct(int id)

searchProduct(String name)
```

---

### Relationships

Use Composition.

Example:

```text
Transaction
 └── List<TransactionItem>

TransactionItem
 └── Product
```

---

## Collections

Use Java Collection Framework.

Preferred:

```java
ArrayList
HashMap
```

Examples:

* Search cache
* Temporary query results
* Transaction items

---

## Database Rules

Database:

PostgreSQL

Connection must use:

```java
PreparedStatement
```

Never use string concatenation for SQL.

Bad:

```java
"SELECT field1, field2 FROM products WHERE id = " + id
```

Good:

```java
SELECT field1, field2 FROM products WHERE id = ?

Then PreparedStatement
```

All CRUD operations must go through DAO classes.

---

## Singleton Pattern

Database connection must use Singleton.

Class:

```text
DatabaseConnection
```

Only one active database connection instance should exist.

---

## Exception Handling

Application must never crash because of user input.

Handle:

* SQLException
* NumberFormatException
* InputMismatchException
* IllegalArgumentException
* NullPointerException

Use custom exceptions when useful.

---

## Logging Rules

File:

```text
system_log.txt
```

Purpose:

Store database failures and unexpected system errors.

Required information:

* Timestamp
* Error message

Use:

```java
BufferedWriter
```

Example:

```text
2026-06-05 13:20:11
Database connection failed
```

Write new error to new line, don't overwrite previous logs.

---

## Multithreading

Create at least one background thread.

Implementation:

```text
ReportGeneratorThread
```

Responsibilities:

Every 10 seconds:

* Count products
* Count customers
* Count transactions
* Show 3 trending products

The thread is started and stopped by `LiveReportView` when the user
enters / exits the Live Report menu option.
This avoids flooding the terminal with automatic background prints.

Behavior:

* Prints report immediately on start (print-first, then sleep)
* Refreshes every 10 seconds
* User presses ENTER to exit the view; the thread is interrupted and stops

Use:

```java
Runnable
```

preferred over extending Thread.

---

## Coding Standards

### Naming

Classes:

```java
PascalCase
```

Methods:

```java
camelCase
```

Constants:

```java
UPPER_SNAKE_CASE
```

---

### Comments

Write comments only when needed.

Prefer self-explanatory code.

---

### AI Assistant Guidelines

When generating code:

1. Respect Layered Architecture.
2. Never place SQL inside Main.
3. Never place business rules inside DAO.
4. Use PreparedStatement.
5. Prefer composition over unnecessary inheritance.
6. Preserve encapsulation.
7. Preserve sealed hierarchy.
8. Prefer Runnable for background tasks.
9. Use PostgreSQL-compatible SQL.
10. Avoid frameworks.

---

## Definition of Done

A feature is complete when:

* User approved the result
* Follows package structure
* Uses OOP principles correctly
* Handles invalid input safely
* Persists data to PostgreSQL
* Uses proper exception handling
* Includes logging when required

---

## UAS Checklist

Mandatory:

* Main class
* Class & Object
* Encapsulation
* Collection Framework
* Inheritance
* Abstraction
* Sealed Class
* Polymorphism
* Object Relationships
* Exception Handling
* JDBC CRUD
* File Logging
* Singleton Pattern
* Multithreading

Every generated solution should help satisfy one or more items from this checklist.
