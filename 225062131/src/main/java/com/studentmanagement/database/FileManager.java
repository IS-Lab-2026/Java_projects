/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.database;
import java.io.*;
import java.util.ArrayList;
/**
 *
 * @author maria
 */
public class FileManager {
  // Save records to a file
    public static void saveData(String fileName, ArrayList<String> data) {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(fileName))) {

            for (String record : data) {
                writer.write(record);
                writer.newLine();
            }

            System.out.println("Data saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Read records from a file
    public static ArrayList<String> readData(String fileName) {

        ArrayList<String> data = new ArrayList<>();

        try (BufferedReader reader =
                new BufferedReader(new FileReader(fileName))) {

            String line;

            while ((line = reader.readLine()) != null) {
                data.add(line);
            }

        } catch (FileNotFoundException e) {
            System.out.println("File does not exist yet.");
        } catch (IOException e) {
            System.out.println("Error reading data: " + e.getMessage());
        }

        return data;
    }  
}
