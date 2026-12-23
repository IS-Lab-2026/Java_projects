# Ikibina Manager

**Student Registration Number:** 225062305  
**Lab:*Java_projects`

## Overview
A Java desktop application for managing Ikibina savings rounds, member records, contributions, and payouts using an MVC-style layout backed by MySQL (`ikibina_db`).

## Project Structure
- `src/ikibina/` — `IkibinaApp.java`, `IkibinaManager.java`, `Member.java`
- `src/com/mycompany/ikibinanamager/` — `DatabaseConnection.java`, `IkibinaDAO.java`, `IkibinaFrame.java`, `TableHeaderStyler.java`
- `database/ikibina_db.sql` — Database schema / setup script for `ikibina_db`

## Setup
1. Import and run `database/ikibina_db.sql` in MySQL to create `ikibina_db`.
2. Update credentials in `DatabaseConnection.java` if your local MySQL user/password differs.
3. Open the project in Apache NetBeans (or compile `src/`) and run `IkibinaApp.java`.
