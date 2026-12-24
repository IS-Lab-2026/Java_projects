# Blood Bank Management System 

A desktop Blood Bank Management System built with **Java (Swing)** in **Apache NetBeans** using the **MVC (Model-View-Controller)** architecture and a **MySQL** database. It streamlines blood bank operations from donor registration and screening to quarantine testing, stock tracking, and issuing compatible blood units to hospitals.

---

## Core Features (Version 1)

* **Authentication & Role-Based Access:** Registration and login with salted SHA-256 password hashing for `ADMIN`, `STAFF`, `HOSPITAL`, and `DONOR` roles.
* **Donor Management & Screening:** Register, search, and manage donors; record screening checks (weight, hemoglobin, blood pressure, health questionnaire) and automatically accept or defer donors.
* **Eligibility Checks:** Enforces a configurable minimum interval between donations (default: 56 days).
* **Quarantine Testing & Release:** New donations start in `QUARANTINE` with `PENDING` test status; only cleared units move to `AVAILABLE` stock, while failed units are marked `DISCARDED`.
* **Component & Expiry Tracking:** Manages `WHOLE_BLOOD`, `RED_CELLS`, `PLASMA`, and `PLATELETS` with component-specific shelf lives and automatic expiration updates.
* **Hospital Requests & Compatibility Matching:** Hospitals submit blood requests; staff approve, reject, or fulfill them using `FOR UPDATE` row locking that prioritizes exact blood group matches before falling back to compatible groups (e.g., `O-` for red cells) by earliest expiry.
* **Low-Stock & Expiry Alerts:** Dashboard banner flags blood groups below the configured threshold and units nearing expiration.
* **Audit Logging:** Records key actions (logins, donor updates, donations, test releases, requests, and issuing) for administrators.

---

## Project Structure (MVC)

```text
src/
├── bloodbank/
│   └── BloodBank.java          # Application entry point
├── config/
│   └── DatabaseConfig.java     # MySQL JDBC connection setup
├── model/
│   ├── User.java
│   ├── Donor.java
│   ├── Screening.java
│   ├── BloodUnit.java
│   └── BloodRequest.java
├── dao/
│   ├── UserDAO.java
│   ├── DonorDAO.java
│   ├── BloodUnitDAO.java
│   ├── BloodRequestDAO.java
│   └── AuditDAO.java
├── service/
│   ├── PasswordUtil.java
│   ├── EligibilityService.java
│   └── CompatibilityService.java
├── controller/
│   ├── AuthController.java
│   └── BloodBankController.java
└── view/
    ├── LoginFrame.java
    └── MainDashboardFrame.java
