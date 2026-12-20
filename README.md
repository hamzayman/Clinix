<h1 align="center">🏥 Clinix</h1>
<p align="center"><b>Smart Hospital Management System</b></p>

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Swing GUI" src="https://img.shields.io/badge/GUI-Swing-4B7BEC">
  <img alt="Storage" src="https://img.shields.io/badge/Storage-Text%20files-6B7280">
  <img alt="Design patterns" src="https://img.shields.io/badge/Design%20patterns-6-8E44AD">
  <img alt="UML diagrams" src="https://img.shields.io/badge/UML%20diagrams-8-2E8B57">
  <img alt="Roles" src="https://img.shields.io/badge/Roles-5-E67E22">
</p>

A desktop hospital management application written in **Java 21** with a **Swing** GUI and **file-based persistence**. Clinix covers the full patient journey, from registration to billing, with **role-based access control** for five types of staff.

Built as the Programming II final project (Alexandria University, Fall 2026).

---

## 📑 Table of contents

[✨ Features](#-features) · [🔐 Roles](#-roles-and-permissions) · [🏗️ Architecture](#-architecture) · [🧩 Design patterns](#-design-patterns) · [💾 Persistence](#-persistence) · [🚀 Getting started](#-getting-started) · [📐 UML](#-uml-documentation) · [👥 Team](#-team)

---

## 🔄 The patient journey

```mermaid
flowchart LR
    A["🧑 Register<br/>patient"] --> B["📅 Book<br/>appointment"]
    B --> C["✅ Check in<br/>(queue)"]
    C --> D["🩺 Consultation<br/>+ prescription"]
    D --> E["💊 Pharmacy<br/>dispense"]
    D --> F["🧾 Invoice"]
    F --> G["💳 Payment"]
```

## ✨ Features

| | Module | What it does |
|---|---|---|
| 🧑‍⚕️ | **Patients** | Register, edit, search and deactivate patient records, with input validation. |
| 🏢 | **Doctors & Departments** | Manage doctors, specialties, consultation fees, working schedules and departments. |
| 📅 | **Appointments** | Book appointments against a doctor's schedule. Each appointment follows a status lifecycle. |
| ⏳ | **Patient Queue** | Check patients in with a priority, call the next patient per doctor, and track waiting time. |
| 🩺 | **Consultations** | Record symptoms, vitals, diagnosis, requested tests and prescriptions. |
| 💊 | **Pharmacy** | Dispense prescriptions and manage medication stock, with low-stock detection. |
| 🧾 | **Billing** | Generate invoices, apply discounts, record partial or full payments, and track unpaid / partially paid / paid status. |
| 📊 | **Reports** | Dashboard summary, revenue by period, appointments per day and cancellation counts. |
| 👤 | **Users** | Admin-only user management. |

The sidebar only shows the modules a user is allowed to use, and every service method checks the permission again before it runs.

## 🖼️ Screenshots

<!-- Replace the paths below with your own screenshots, for example docs/login.png -->
| Login | Dashboard |
|---|---|
| ![Login](docs/login.png) | ![Dashboard](docs/dashboard.png) |

| Patient queue | Billing |
|---|---|
| ![Queue](docs/queue.png) | ![Billing](docs/billing.png) |

## 🔐 Roles and permissions

| Role | Main permissions |
|---|---|
| 🛡️ **Admin** | Manage users, doctors and departments; view reports and schedules |
| 🗂️ **Receptionist** | Register and edit patients, book appointments, manage the queue |
| 🩺 **Doctor** | View schedule and medical history, manage the queue, record consultations, prescribe |
| 💊 **Pharmacist** | Dispense medication, manage inventory |
| 💰 **Accountant** | Generate invoices, record payments, view billing reports |

## 🏗️ Architecture

The code follows a layered design. Each layer only talks to the layer below it.

```mermaid
flowchart TD
    GUI["🖥️ GUI (Swing)<br/>hospital.gui"]
    FAC["🚪 HospitalFacade"]
    SVC["⚙️ Services<br/>hospital.service"]
    REP["🗄️ Repositories<br/>hospital.repository"]
    DAT[("📁 data/*.txt")]
    SUP["🔧 Supporting packages<br/>security · validation · exception · util"]

    GUI --> FAC --> SVC --> REP --> DAT
    SVC -.-> SUP
    REP -.-> SUP
```

| Package | Responsibility |
|---|---|
| `hospital.gui` | Swing frames, panels and dialogs |
| `hospital.service` | Business rules, one service per module (all extend `BaseService`, which enforces permissions) |
| `hospital.service.BillingService` | Invoice pricing with the Decorator chain |
| `hospital.repository` | Generic `Repository<T>`, `FileRepository<T>` and 10 concrete repositories |
| `hospital.model` | Domain classes, with `Appointment`, `Consultation` and `Queue` sub-packages |
| `hospital.payment` | `Invoice`, `InvoiceItem`, `Payment`, `InvoiceState`, `Money` |
| `hospital.security` | `Role`, `RoleFactory`, five role classes, `Permission` |
| `hospital.validation` | Input rules and validators |
| `hospital.exception` | `HospitalException` and its subclasses |
| `hospital.util` | `IdGenerator`, `PasswordHasher`, `DataSeeder` |

## 🧩 Design patterns

| Pattern | Where it is used |
|---|---|
| 🎭 **Strategy** | `Role` interface with one class per role. Each role decides its own permissions. |
| 🔁 **State** | `AppointmentState` with one class per status. Illegal transitions throw an exception. |
| 🏭 **Factory** | `RoleFactory.fromName(...)` creates the right role object from a stored name. |
| 🚪 **Facade** | `HospitalFacade` gives the GUI one entry point for workflows such as booking, check-in and completing a visit. |
| 🎁 **Decorator** | `Charge` with `ConsultationCharge`, `ExtraServiceDecorator`, `MedicationDecorator` and `DiscountDecorator` to build an invoice step by step. |
| 📐 **Template Method** | `FileRepository<T>` handles loading, saving and ID generation. Subclasses only define how to turn an entity into a line and back. |

### Appointment lifecycle (State pattern)

```mermaid
stateDiagram-v2
    [*] --> Booked
    Booked --> CheckedIn: checkIn()
    CheckedIn --> InProgress: startConsultation()
    InProgress --> Completed: complete()
    Booked --> Cancelled: cancel()
    CheckedIn --> Cancelled: cancel()
    Completed --> [*]
    Cancelled --> [*]
```

## 💾 Persistence

Data is stored as plain text files in the `data/` folder, one file per entity (`patients.txt`, `doctors.txt`, `appointments.txt`, and so on). The generic `FileRepository<T>` provides:

- 🛟 **Safe saving:** it writes to a temporary file and then replaces the original, so a failed write cannot corrupt existing data.
- ↩️ **Rollback:** the in-memory change is undone if the file write fails.
- 🧾 **Readable errors:** a bad line in a file raises a `StorageException`.
- 🔢 **Automatic IDs:** `IdGenerator` builds IDs from the existing data:

| Entity | Example |
|---|---|
| Patient | `P-1001` |
| Doctor | `D-1001` |
| Appointment | `A-1001` |
| Consultation | `C-1001` |
| Invoice | `INV-1001` |
| Payment | `PAY-001` |

## 🚀 Getting started

**Requirements:** JDK 21 or newer.

```bash
git clone https://github.com/hamzayman/Clinix.git
cd Clinix
javac -d out $(find src -name "*.java")
java -cp out hospital.Main
```

You can also open the folder in IntelliJ IDEA and run `hospital.Main`. Run the application from the project root so it finds the `data/` folder.

### 🔑 Demo accounts

On first launch the app creates these users (for testing only; change them before real use):

| Role | Username | Password |
|---|---|---|
| 🛡️ Admin | `admin` | `admin123` |
| 🗂️ Receptionist | `reception` | `reception1` |
| 🩺 Doctor | `doctor` | `doctor123` |
| 💊 Pharmacist | `pharmacist` | `pharma123` |
| 💰 Accountant | `accountant` | `account1` |

Passwords are stored hashed.

## 📐 UML documentation

The `UML/` folder contains the draw.io sources and PDF exports for 8 diagram types:

| Structure | Behaviour |
|---|---|
| Class diagram | Use case diagram |
| Package diagram | State diagram |
| Object diagram | Sequence diagrams |
| | Activity diagram |
| | Communication diagram |

## 📂 Project structure

```
Clinix/
├── src/hospital/
│   ├── gui/  service/  repository/  model/  payment/
│   ├── security/  validation/  exception/  util/
│   ├── Main.java        # wires everything together
│   └── AppContext.java  # gives the GUI access to the facade and repositories
├── data/                # text-file storage
└── UML/                 # diagrams (.drawio and .pdf)
```

## 👥 Team

- Moaaz Mohamed
Hamza Ayman
Salwa Mohmed
