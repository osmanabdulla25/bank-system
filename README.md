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

## Example usage

```
=== Osman Bank ===
1. Register customer
2. Open account
3. Deposit
4. Withdraw
5. Transfer
6. Show statement
7. List customer accounts
8. Apply monthly interest
0. Exit
> 1
Full name: Anna Svensson
Personal number (YYMMDD-NNNN): 811228-9874
Registered Anna Svensson (C0001)
> 2
Customer id: C0001
Account type (1 = savings, 2 = checking): 2
Overdraft limit: 500
Choose a 4-digit PIN: 1234
Opened Checking account SE55 9170 0000 0000 0000 0018
> 3
Account number: SE55 9170 0000 0000 0000 0018
Amount: 1500
New balance: 1,500.00 SEK
```

Account numbers can be typed with or without spaces. Withdrawals, transfers
and statements ask for the account's PIN.
