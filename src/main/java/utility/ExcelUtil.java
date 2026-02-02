package utility;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel Utility - Reads input data and writes output results
 */
public class ExcelUtil {

    /**
     * Read accounts/search terms from input Excel
     * Expects data in first column (Column A)
     */
    /**
     * Read test data (Search Term and Match Text) from input Excel
     * Returns a List of Maps, where each Map represents a row
     */
    public static List<Map<String, String>> readTestDataFromExcel(String filePath) {
        List<Map<String, String>> testDataList = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(new File(filePath));
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            
            // Find header columns
            int searchTermCol = 0;
            int matchTextCol = 1;
            
            // Skip header row
            int startRow = 1;

            // Read data rows
            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Cell searchCell = row.getCell(searchTermCol);
                    Cell matchCell = row.getCell(matchTextCol);
                    
                    if (searchCell != null) {
                        String searchTerm = getCellValueAsString(searchCell).trim();
                        String matchText = (matchCell != null) ? getCellValueAsString(matchCell).trim() : "";
                        
                        if (!searchTerm.isEmpty()) {
                            Map<String, String> rowData = new LinkedHashMap<>();
                            rowData.put("SearchTerm", searchTerm);
                            rowData.put("MatchText", matchText);
                            testDataList.add(rowData);
                        }
                    }
                }
            }

            System.out.println("Loaded " + testDataList.size() + " test data rows from: " + filePath);

        } catch (FileNotFoundException e) {
            System.out.println("Excel file not found: " + filePath);
            System.out.println("Creating sample input file with user requirements...");
            createSampleInputFile(filePath);
            // Recursive call to read the newly created file
            return readTestDataFromExcel(filePath);
        } catch (IOException e) {
            System.out.println("Error reading Excel: " + e.getMessage());
        }

        return testDataList;
    }
    
    // Keeping this for backward compatibility if needed, but delegating
    public static List<String> readAccountsFromExcel(String filePath) {
        List<Map<String, String>> data = readTestDataFromExcel(filePath);
        List<String> accounts = new ArrayList<>();
        for (Map<String, String> row : data) {
            accounts.add(row.get("SearchTerm"));
        }
        return accounts;
    }

    /**
     * Write test results to output Excel
     * Column A: Account/Search Term
     * Column B: Status (Pass/Fail)
     */
    public static void writeResultsToExcel(String filePath, Map<String, String> results) {
        try (Workbook workbook = new XSSFWorkbook()) {
// ... (rest of write method remains similar, logic handles map)
            Sheet sheet = workbook.createSheet("Test Results");

            // Create styles
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle passStyle = createPassStyle(workbook);
            CellStyle failStyle = createFailStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // Create header row
            Row headerRow = sheet.createRow(0);
            
            Cell accountHeader = headerRow.createCell(0);
            accountHeader.setCellValue("Search Term");
            accountHeader.setCellStyle(headerStyle);

            Cell statusHeader = headerRow.createCell(1);
            statusHeader.setCellValue("Status");
            statusHeader.setCellStyle(headerStyle);
            
            Cell notesHeader = headerRow.createCell(2);
            notesHeader.setCellValue("Notes");
            notesHeader.setCellStyle(headerStyle);

            Cell timestampHeader = headerRow.createCell(3);
            timestampHeader.setCellValue("Timestamp");
            timestampHeader.setCellStyle(headerStyle);

            // Write data rows
            int rowNum = 1;
            for (Map.Entry<String, String> entry : results.entrySet()) {
                Row row = sheet.createRow(rowNum++);

                Cell accountCell = row.createCell(0);
                accountCell.setCellValue(entry.getKey());
                accountCell.setCellStyle(dataStyle);

                // Split value if it contains status|notes
                String fullValue = entry.getValue();
                String status = fullValue;
                String notes = "";
                
                if (fullValue.contains("|")) {
                    String[] parts = fullValue.split("\\|", 2);
                    status = parts[0];
                    notes = parts[1];
                }

                Cell statusCell = row.createCell(1);
                statusCell.setCellValue(status);
                statusCell.setCellStyle(
                        status.equalsIgnoreCase("Pass") ? passStyle : failStyle);
                
                Cell notesCell = row.createCell(2);
                notesCell.setCellValue(notes);
                notesCell.setCellStyle(dataStyle);

                Cell timestampCell = row.createCell(3);
                timestampCell.setCellValue(java.time.LocalDateTime.now().toString());
                timestampCell.setCellStyle(dataStyle);
            }

            // Auto-size columns
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);
            sheet.autoSizeColumn(3);

            // Create directory if needed
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            // Write to file
            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

            System.out.println("Results saved to: " + filePath);
            System.out.println("Total results: " + results.size());

        } catch (IOException e) {
            System.out.println("Error writing Excel: " + e.getMessage());
        }
    }

    /**
     * Create sample input file with User's specific data
     */
    public static void createSampleInputFile(String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Input Data");

            // Header
            Row headerRow = sheet.createRow(0);
            
            Cell headerCell1 = headerRow.createCell(0);
            headerCell1.setCellValue("Search Term");
            headerCell1.setCellStyle(createHeaderStyle(workbook));
            
            Cell headerCell2 = headerRow.createCell(1);
            headerCell2.setCellValue("match text");
            headerCell2.setCellStyle(createHeaderStyle(workbook));

            // User's requested data
            String[][] testData = {
                {"apple", "128 GB ROM"},
                {"laptop", "AMD Ryzen 7 Octa Core Processor"},
                {"apple", "128 GB ROM"},
                {"camera", "Canon EOS R50 V Mirrorless Camera Body withRF-S14-30mm"}
            };

            for (int i = 0; i < testData.length; i++) {
                Row row = sheet.createRow(i + 1);
                Cell cell1 = row.createCell(0);
                cell1.setCellValue(testData[i][0]);
                
                Cell cell2 = row.createCell(1);
                cell2.setCellValue(testData[i][1]);
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            // Create directory if needed
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }

            System.out.println("Sample input file created: " + filePath);

        } catch (IOException e) {
            System.out.println("Error creating sample file: " + e.getMessage());
        }
    }

    /**
     * Get cell value as string
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                }
                double numValue = cell.getNumericCellValue();
                if (numValue == Math.floor(numValue)) {
                    return String.valueOf((long) numValue);
                }
                return String.valueOf(numValue);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return "";
        }
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static CellStyle createPassStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static CellStyle createFailStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.DARK_RED.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
