<div align="center">

# Employee Management System

**A Java Swing desktop app for keeping employee records**

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java_Swing-5382A1)
![Storage](https://img.shields.io/badge/Storage-text_file-6c757d)

[Features](#features) · [Screenshots](#screenshots) · [Run it](#run-it) · [How it works](#how-it-works)

<br>

<img src="screenshots/view-employees.png" alt="View Employee screen: a table of employees with name, father's name, date of birth, salary, address, phone, email, education, designation, NID number and employee ID" width="100%">

</div>

---

## About

Many small offices still keep staff details on paper or in scattered spreadsheets. This desktop app gives them one place to add, look up, update and remove employee records through a simple window-based interface.

It was built in **Java with Swing** to practise object-oriented design, event handling, GUI layout and file handling.

---

## Features

- **Sign-in screen** before the main menu
- **Add employees** with name, father's name, date of birth, salary, address, phone, email, education, designation and NID number. Each new employee gets a random employee ID.
- **View all employees** in a table, and **search by employee ID**
- **Update** an employee's details from the View screen
- **Remove** an employee by choosing their ID
- **Input checks** on the sign-in and update screens, with a message when details are wrong
- **Splash screen** when the app starts

---

## Screenshots

| Main menu | Add an employee |
|:---:|:---:|
| <img src="screenshots/menu.png" alt="Main menu with Add Employee, View Employee and Remove Employee buttons" width="100%"> | <img src="screenshots/add-employee.png" alt="Add Employee Detail form" width="100%"> |
| **View and search** | **Remove an employee** |
| <img src="screenshots/view-employees.png" alt="Employee table with search by ID" width="100%"> | <img src="screenshots/remove-employee.png" alt="Remove Employee screen with an employee ID list" width="100%"> |

The screenshots show sample data. Some screens also show pictures from an `Icons/` folder, which is not included in this repository, so those areas are blank in the screenshots.

---

## Run it

You need the **Java Development Kit (JDK) 8 or later**.

```bash
git clone https://github.com/Mohaimenur007/MY-PROJECT-1.1.git
cd MY-PROJECT-1.1
javac *.java
java Start
```

You can also open the folder in Eclipse, IntelliJ IDEA or NetBeans and run `Start.java`.

**Sign in with:**

| Username | Password |
|---|---|
| `java` | `1234` |

Records are saved in `employee_details.txt` in the folder you run the app from. The file is created automatically when you add the first employee.

---

## How it works

### Screens

```
Start ─► Splash ─► FrameIntro (sign in) ─► SecondFrame (main menu)
                                              ├─► AddEmployee
                                              ├─► ViewEmployee ─► UpdateEmployee
                                              └─► RemoveEmployee
```

| File | Purpose |
|---|---|
| `Start.java` | Entry point: opens the splash screen |
| `Splash.java` | Splash screen shown at start-up |
| `FrameIntro.java` | Sign-in screen |
| `SecondFrame.java` | Main menu |
| `AddEmployee.java` | Form for a new employee |
| `Information.java` | Holds an employee's details and writes them to the file |
| `ViewEmployee.java` | Table of all employees, search by ID |
| `UpdateEmployee.java` | Edit form for the selected employee |
| `RemoveEmployee.java` | Delete an employee by ID |

### Data format

Each employee is one line in `employee_details.txt`, with the fields separated by tabs:

```
Name  Father's name  Date of birth  Salary  Address  Phone  Email  Education  Designation  NID  Employee ID
```

Removing an employee rewrites the file without that line.

---

## Known limitations

- **Updating adds a new line.** The edited record is added to the end of the file and the old line stays, so the employee can appear twice after an update.
- **Number fields:** salary, phone and NID are stored as whole numbers. Letters in these fields on the Add form stop the save without a message, phone numbers lose their leading 0, and NID numbers longer than 10 digits don't fit.
- **Fixed sign-in:** the username and password are written in the code.
- **Missing images:** the `Icons/` folder used by some screens is not in the repository.
- **Random IDs** are not checked against existing ones, so two employees could rarely get the same ID.

## Ideas for improvement

- Replace the line when updating, instead of adding a new one
- Keep phone and NID numbers as text, and show a message for invalid input
- Store accounts with hashed passwords instead of fixed values
- Move records to a database such as MySQL or SQLite
- Add sorting and export to CSV

---

## What I learned

- Building multi-window desktop apps with Java Swing
- Event-driven programming with action listeners
- Reading and writing structured data with Java file handling
- CRUD (create, read, update, delete) operations

## Author

**Mohaimenur Rahman Mahin**, B.Sc. in Computer Science and Engineering, American International University-Bangladesh (AIUB)

## License

**All rights reserved.** © 2026 Mohaimenur Rahman Mahin. You are welcome to view this repository, but you need my written permission to copy, download for reuse, modify or share any part of it. To ask, email [mohaimenurrahmanmahin6883@gmail.com](mailto:mohaimenurrahmanmahin6883@gmail.com). See [LICENSE](LICENSE) for the full terms.
