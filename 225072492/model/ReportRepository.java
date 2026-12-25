/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportRepository {
    private static final String FILE_NAME = "waterwatch_reports.txt";
    private final List<WaterReport> reports;
    private int nextId = 1;

    public ReportRepository() {
        reports = new ArrayList<>();
        loadFromFile();
    }

    public void addReport(String problemType, String location, String description, String status) {
        String today = LocalDate.now().toString();
        WaterReport report = new WaterReport(nextId++, problemType, location, description, status, today);
        reports.add(report);
        saveToFile();
    }

    public List<WaterReport> getAllReports() {
        return new ArrayList<>(reports);
    }

    public List<WaterReport> filterReports(String keyword, String typeFilter, String statusFilter) {
        List<WaterReport> result = new ArrayList<>();
        String search = keyword == null ? "" : keyword.trim().toLowerCase();

        for (WaterReport r : reports) {
            boolean matchesKeyword = search.isEmpty()
                    || r.getLocation().toLowerCase().contains(search)
                    || r.getDescription().toLowerCase().contains(search);

            boolean matchesType = typeFilter == null || typeFilter.equals("All Types")
                    || r.getProblemType().equalsIgnoreCase(typeFilter);

            boolean matchesStatus = statusFilter == null || statusFilter.equals("All Statuses")
                    || r.getStatus().equalsIgnoreCase(statusFilter);

            if (matchesKeyword && matchesType && matchesStatus) {
                result.add(r);
            }
        }
        return result;
    }

    public boolean updateStatus(int reportId, String newStatus) {
        for (WaterReport r : reports) {
            if (r.getId() == reportId) {
                r.setStatus(newStatus);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public int countByStatus(String status) {
        int count = 0;
        for (WaterReport r : reports) {
            if (r.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }
        return count;
    }

    public int countResolved() {
        return countByStatus("Resolved");
    }

    public int getTotalCount() {
        return reports.size();
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (WaterReport r : reports) {
                String safeDesc = r.getDescription().replace("|", "/").replace("\n", " ");
                String safeLoc = r.getLocation().replace("|", "/");
                writer.println(r.getId() + "|" + r.getProblemType() + "|" + safeLoc + "|" + safeDesc + "|" + r.getStatus() + "|" + r.getDateReported());
            }
        } catch (IOException e) {
            System.err.println("Error saving reports: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length == 6) {
                    int id = Integer.parseInt(parts[0]);
                    reports.add(new WaterReport(id, parts[1], parts[2], parts[3], parts[4], parts[5]));
                    if (id >= nextId) {
                        nextId = id + 1;
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading reports: " + e.getMessage());
        }
    }
}
