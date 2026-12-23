package com.studymate.dao;

import com.studymate.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() { }

    public static void initialize() throws Exception {
        String[] sql = {
            "CREATE TABLE IF NOT EXISTS subjects (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, code TEXT, lecturer TEXT, color TEXT)",
            "CREATE TABLE IF NOT EXISTS assignments (id INTEGER PRIMARY KEY AUTOINCREMENT, subject_id INTEGER, title TEXT NOT NULL, description TEXT, due_date TEXT NOT NULL, estimated_hours REAL NOT NULL DEFAULT 1, priority TEXT NOT NULL DEFAULT 'MEDIUM', completed INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(subject_id) REFERENCES subjects(id) ON DELETE SET NULL)",
            "CREATE TABLE IF NOT EXISTS availability (id INTEGER PRIMARY KEY AUTOINCREMENT, label TEXT NOT NULL, date TEXT NOT NULL, start_time TEXT NOT NULL, end_time TEXT NOT NULL, kind TEXT NOT NULL DEFAULT 'AVAILABLE', notes TEXT)",
            "CREATE TABLE IF NOT EXISTS study_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, assignment_id INTEGER, title TEXT NOT NULL, session_date TEXT NOT NULL, start_time TEXT NOT NULL, end_time TEXT NOT NULL, completed INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(assignment_id) REFERENCES assignments(id) ON DELETE SET NULL)"
        };
        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
            for (String statement : sql) s.execute(statement);
        }
    }
}
