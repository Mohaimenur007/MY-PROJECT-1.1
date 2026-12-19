<div align="center">

# Employee Management System

**A Java Swing desktop app for staff records, plus a 3D web version you can try in the browser**

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java_Swing-5382A1)
![Web](https://img.shields.io/badge/Web-HTML_·_CSS_·_JS-F7DF1E?logo=javascript&logoColor=black)
![Storage](https://img.shields.io/badge/Storage-text_file-6c757d)

[**▶ Try the web version**](https://mohaimenur007.github.io/MY-PROJECT-1.1/) · [Features](#features) · [Screenshots](#screenshots) · [Run it](#run-the-desktop-app) · [How it works](#how-it-works)

<br>

<img src="screenshots/how-it-works.gif" alt="3D isometric animation of an HR office: the admin signs in, a new employee is added after a validation error is fixed, the 3D dashboard updates, a salary is edited in place, and the employee is removed" width="100%">

<sub>How it works: sign in → add (with validation) → 3D dashboard → edit in place → remove</sub>

</div>

---

## About

Many small offices still keep staff details on paper or in scattered spreadsheets. This app gives them one place to add, look up, edit and remove employee records.

It comes in two versions:

- **Desktop app** in Java Swing. Every screen is custom-painted, with smooth animations, 3D charts and the same light blue-and-lime look as the web version.
- **Web version** in plain HTML, CSS and JavaScript, with a light design and motion. It opens with a landing page: a sky-blue hero with a 3D deck of employee records that follows your mouse, a moving row of cards, number cards that count up, and a scroll-driven walk-through of adding, finding, editing and removing staff. It runs in any browser and saves its data in that browser. [Open it here.](https://mohaimenur007.github.io/MY-PROJECT-1.1/)

---

## Features

**Sign in**
- Animated sign-in screen over a sky-blue background with floating glass cubes, with a loading splash
- The password is stored as a salted hash, and the card shakes on a wrong password
- Change the username and password from **Settings**

**Dashboard**
- Count-up cards: number of employees, monthly payroll, average salary and job titles
- **Isometric 3D bar chart** of headcount by job title, with bars that grow in and lift on hover
- Animated donut chart of education levels, and a list of the latest employees
- Web version: a side panel with each employee's full details, smooth page transitions, animated toasts and confirm dialogs

**Employees**
- Table with avatars, ID badges and salaries, plus live search by any field
- Edit or remove from the table (double-click a row to edit); removing asks for confirmation first
- Smooth slide and fade transitions between pages, and toast messages for each action

**Add and edit form**
- Every field is checked before saving, with the problem shown under the field:
  - date of birth must be a real date, and the employee must be at least 16
  - phone must be 11 digits starting with `01`
  - email must be valid
  - NID must be 10, 13 or 17 digits
  - salary must be a positive number
- Every new employee gets a **unique** 5-digit ID

---

## Screenshots

The desktop app and the web version share one look: white screens, one blue accent, and lime for highlights.

### Desktop app (Java Swing)

<img src="screenshots/desktop-login.png" alt="Desktop sign-in: a white card over a sky-blue background with floating glass cubes" width="100%">
<p align="center"><sub>Sign in, with a clear message when the password is wrong</sub></p>

<img src="screenshots/desktop-dashboard.png" alt="Desktop dashboard with count-up cards, a 3D bar chart of job titles, an education donut and recent employees" width="100%">
<p align="center"><sub>Dashboard: headcount, payroll, 3D chart by job title, education and the newest employees</sub></p>

<img src="screenshots/desktop-employees.png" alt="Desktop employee table with avatars, ID badges, salaries and search" width="100%">
<p align="center"><sub>Employees: search, select a row, then edit or delete</sub></p>

<img src="screenshots/desktop-form.png" alt="Desktop add-employee form with a message under each field that needs fixing" width="100%">
<p align="center"><sub>Add or edit: every field is checked before saving</sub></p>

### Web version

<img src="screenshots/web-home.jpg" alt="Web landing page: sky-blue hero with a 3D deck of employee records and a row of floating cards" width="100%">
<p align="center"><sub>Landing page</sub></p>

<img src="screenshots/web-dashboard.jpg" alt="Web dashboard with headcount, payroll, job titles and education" width="100%">
<p align="center"><sub>Dashboard</sub></p>

<img src="screenshots/web-employees.jpg" alt="Web employee table with search" width="100%">
<p align="center"><sub>Employees</sub></p>

<img src="screenshots/web-form.jpg" alt="Web employee form with validation" width="100%">
<p align="center"><sub>Add or edit</sub></p>

All names and numbers in the screenshots are sample data.

---

## Run the desktop app

You need the **Java Development Kit (JDK) 8 or later**.

```bash
git clone https://github.com/Mohaimenur007/MY-PROJECT-1.1.git
cd MY-PROJECT-1.1
javac *.java
java Start
```

You can also open the folder in Eclipse, IntelliJ IDEA or NetBeans and run `Start.java`.

**First sign-in:**

| Username | Password |
|---|---|
| `java` | `1234` |

Change these in **Settings** after you sign in. The new sign-in is saved in `users.properties` as a salted hash.

Records are kept in `employee_details.txt` in the folder you run the app from. The repository includes 12 sample employees.

## Use the web version

Open **[mohaimenur007.github.io/MY-PROJECT-1.1](https://mohaimenur007.github.io/MY-PROJECT-1.1/)** and sign in with `java` / `1234`. It needs no installation.

The web version keeps its data in your browser only. You can reset it to the sample data in **Settings**. To run it offline, open `docs/index.html`.

---

## How it works

### Files

| File | Purpose |
|---|---|
| `Start.java` | Entry point: sets up the look and opens the sign-in screen |
| `LoginFrame.java` | Splash, sign-in card and the 3D cube logo |
| `MainFrame.java` | Window with the sidebar, page transitions and toast messages |
| `DashboardView.java` | KPI cards, 3D bar chart, education donut, recent employees |
| `EmployeesView.java` | Searchable employee table with edit and remove |
| `EmployeeForm.java` | Add and edit form with field checks |
| `SettingsView.java` | Change the username and password |
| `Employee.java` | One employee record |
| `EmployeeStore.java` | Loads, saves, adds, updates and removes records; creates unique IDs; checks the fields |
| `Auth.java` | Checks the password against a salted SHA-256 hash |
| `Theme.java` | Colours, fonts, animation helpers, buttons, fields and icons drawn in code |
| `Scene3D.java` | Animated sky background with floating glass cubes |
| `IsoBarChart.java` | Isometric 3D bar chart |
| `docs/index.html` | The web version: one file with no libraries |

### Data format

Each employee is one line in `employee_details.txt`, with the fields separated by tabs:

```
Name  Father's name  Date of birth  Salary  Address  Phone  Email  Education  Designation  NID  Employee ID
```

Saving rewrites the whole file through a temporary file, so a crash during a save can't leave it half-written.

---

## Fixed in this version

| Before | Now |
|---|---|
| Updating an employee added a second line, so they appeared twice | The old line is replaced, and duplicates left by older versions are merged when the file loads |
| Letters in salary, phone or NID stopped the save with no message; phone numbers lost their leading 0; long NIDs didn't fit | These fields are stored as text and checked, with a clear message under the field |
| The username and password were written in the code | They are stored as a salted hash and can be changed in Settings |
| Some screens needed an `Icons/` folder that wasn't in the repository | Every icon is drawn in code, so no image files are needed |
| Random IDs could repeat | Each new ID is checked against existing ones |
| Compiled `.class` files were in the repository | They are ignored by `.gitignore` |

## Ideas for next steps

- Move records to a database such as MySQL or SQLite
- Export the table to CSV or PDF
- Add departments, leave and attendance

---

## What I learned

- Designing custom Swing components with Java 2D, and animating them with timers and easing
- Drawing 3D shapes with projection and isometric maths
- Event-driven programming, CRUD (create, read, update, delete) operations and safe file handling
- Checking user input and storing passwords as salted hashes
- Turning a desktop app into a browser app with HTML, CSS and JavaScript

## Author

**Mohaimenur Rahman Mahin**, B.Sc. in Computer Science and Engineering, American International University-Bangladesh (AIUB)

## License

**All rights reserved.** © 2026 Mohaimenur Rahman Mahin. You are welcome to view this repository, but you need my written permission to copy, download for reuse, modify or share any part of it. To ask, email [mohaimenurrahmanmahin6883@gmail.com](mailto:mohaimenurrahmanmahin6883@gmail.com). See [LICENSE](LICENSE) for the full terms.
