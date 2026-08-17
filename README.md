# Bank System

A small console banking system written in plain Java 21. It models customers,
savings and checking accounts, transfers and interest, and is built without any
external libraries, frameworks or build tools - just the JDK.

The project was written as a portfolio exercise in object-oriented design,
careful money handling with `BigDecimal` and testing without a test framework.

## Features

- **Customers** identified by Swedish personal numbers (personnummer), validated
  with the real date and Luhn check-digit rules
- **Savings accounts** with monthly compounding interest and a limit on the
  number of withdrawals per month
- **Checking accounts** with a configurable overdraft limit
- **Transfers** that are atomic: if the receiving side fails, the withdrawal is
  rolled back and the history looks as if nothing happened
- **Swedish-style IBANs** (`SE` + mod 97 check digits + bank code + account
  number with Luhn check digit)
- **PIN security**: PINs are stored as salted SHA-256 hashes and an account is
  locked after three wrong attempts
- **Account statements** rendered as a formatted text table
- `BigDecimal` for every amount - no floating point money

## Requirements

- JDK 21 or newer (`javac` and `java` on your `PATH`)

## Build and run

From the project root:

```bash
# compile
javac -d out $(find src/main/java -name "*.java")

# start the console app
java -cp out se.osman.banksystem.BankApp
```

On Windows PowerShell you can compile with:

```powershell
javac -d out (Get-ChildItem -Recurse src/main/java -Filter *.java).FullName
```
