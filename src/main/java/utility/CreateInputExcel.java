package utility;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Utility to create input Excel file with search terms
 */
public class CreateInputExcel {
    
    public static void main(String[] args) {
        // Data from user's image: Search Term -> match text
        String[][] testData = {
            {"apple", "128 GB ROM"},
            {"laptop", "AMD Ryzen 7 Octa Core Processor"},
            {"apple", "128 GB ROM"},
            {"camera", "Canon EOS R50 V Mirrorless Camera Body withRF-S14-30mm"}
        };
        String filePath = "testdata/InputAccounts.xlsx";
        
        createInputFile(filePath, testData);
    }
    
    public static void createInputFile(String filePath, String[][] testData) {
        try (Workbook workbook = new XSSFWorkbook()) {
            
            Sheet sheet = workbook.createSheet("Input Data");
            
            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            font.setFontHeightInPoints((short) 12);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // Header row
            Row headerRow = sheet.createRow(0);
            
            Cell headerCell1 = headerRow.createCell(0);
            headerCell1.setCellValue("Search Term");
            headerCell1.setCellStyle(headerStyle);
            
            Cell headerCell2 = headerRow.createCell(1);
            headerCell2.setCellValue("match text");
            headerCell2.setCellStyle(headerStyle);
            
            // Data style
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            
            // Data rows
            for (int i = 0; i < testData.length; i++) {
                Row row = sheet.createRow(i + 1);
                
                // Search Term
                Cell cell1 = row.createCell(0);
                cell1.setCellValue(testData[i][0]);
                cell1.setCellStyle(dataStyle);
                
                // Match Text
                Cell cell2 = row.createCell(1);
                cell2.setCellValue(testData[i][1]);
                cell2.setCellStyle(dataStyle);
            }
            
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            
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
            
            System.out.println("Input file created: " + filePath);
            System.out.println("Input file created with " + testData.length + " entries");
            
        } catch (IOException e) {
            System.out.println("Error creating input file: " + e.getMessage());
        }
    }
}
