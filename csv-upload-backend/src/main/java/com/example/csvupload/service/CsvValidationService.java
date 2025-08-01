package com.example.csvupload.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CsvValidationService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String NAME_HEADER = "Name";
    private static final String DATE_OF_BIRTH_HEADER = "DateOfBirth";

    public Map<String, Object> validateCsv(MultipartFile file) {
        var response = new HashMap<String, Object>();
        var errors = new ArrayList<Map<String, Object>>();

        try {
            if (file.isEmpty()) {
                response.put("status", "error");
                response.put("message", "File is empty");
                return response;
            }

            try (var reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
                 var csvParser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader)) {

                // Validate headers
                var headers = csvParser.getHeaderMap();
                if (!headers.containsKey(NAME_HEADER) || !headers.containsKey(DATE_OF_BIRTH_HEADER)) {
                    response.put("status", "error");
                    response.put("message", "CSV must contain 'Name' and 'DateOfBirth' columns");
                    return response;
                }

                int rowNumber = 2; // Data rows start at 2 (header is row 1)
                
                for (CSVRecord record : csvParser) {
                    validateRecord(record, rowNumber, errors);
                    rowNumber++;
                }

                if (errors.isEmpty()) {
                    response.put("status", "success");
                } else {
                    response.put("status", "error");
                    response.put("errors", errors);
                }

            }
        } catch (IOException e) {
            response.put("status", "error");
            response.put("message", "Error processing CSV file: " + e.getMessage());
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Unexpected error: " + e.getMessage());
        }

        return response;
    }

    private void validateRecord(CSVRecord record, int rowNumber, List<Map<String, Object>> errors) {
        var name = record.get(NAME_HEADER);
        var dateOfBirth = record.get(DATE_OF_BIRTH_HEADER);

        // Validate Name
        if (name == null || name.trim().isEmpty()) {
            var error = new HashMap<String, Object>();
            error.put("row", rowNumber);
            error.put("message", "Name is missing");
            errors.add(error);
        }

        // Validate DateOfBirth
        if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) {
            var error = new HashMap<String, Object>();
            error.put("row", rowNumber);
            error.put("message", "DateOfBirth is missing");
            errors.add(error);
        } else {
            try {
                LocalDate.parse(dateOfBirth.trim(), DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                var error = new HashMap<String, Object>();
                error.put("row", rowNumber);
                error.put("message", "Invalid DateOfBirth format, expected yyyy-MM-dd");
                errors.add(error);
            }
        }
    }
}
