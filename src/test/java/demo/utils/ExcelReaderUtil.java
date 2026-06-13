package demo.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ExcelReaderUtil {

    public static Object[][] readExcelData(String fileName) {
        System.out.println("Reading data from: " + fileName);
        
        // Use try-with-resources to automatically close workbook and stream
        try (InputStream file = new FileInputStream(fileName);
             Workbook workbook = new XSSFWorkbook(file)) {
            
            Sheet sheet = workbook.getSheetAt(0); // Read the first sheet
            if (sheet == null) {
                return new Object[0][0];
            }

            List<Object[]> records = new ArrayList<>();
            int startRow = sheet.getFirstRowNum() + 1; // Skip the header row
            int totalRows = findLastNonBlankRow(sheet);

            for (int i = startRow; i <= totalRows; i++) {
                Row row = sheet.getRow(i);
                
                // Skip if the entire row object is physically missing or completely blank
                if (row == null || isRowBlank(row)) {
                    continue; 
                }

                List<Object> columns = new ArrayList<>();
                // Dynamically find the last active column for this specific row
                int lastColNum = findLastNonBlankColumn(row);

                for (int j = 0; j <= lastColNum; j++) {
                    // Safe fetch: Returns BLANK cell type instead of null if cell is empty
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    columns.add(getCellValue(cell));
                }
                
                records.add(columns.toArray());
            }

            System.out.println("Data extraction complete. Total rows parsed: " + records.size());
            return records.toArray(new Object[0][]);

        } catch (Exception e) {
            System.err.println("Error while reading Excel file: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Find the last non-blank row index in a sheet
    public static int findLastNonBlankRow(Sheet sheet) {
        int lastNonBlankRowNum = -1;
        if (sheet != null) {
            for (int i = sheet.getFirstRowNum(); i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && !isRowBlank(row)) {
                    lastNonBlankRowNum = i;
                }
            }
        }
        return lastNonBlankRowNum;
    }

    // Find the last non-blank column index in a given row
    public static int findLastNonBlankColumn(Row row) {
        int lastNonBlankColumnNum = -1;
        if (row != null) {
            for (int j = row.getFirstCellNum(); j < row.getLastCellNum(); j++) {
                Cell cell = row.getCell(j, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell != null && cell.getCellType() != CellType.BLANK) {
                    lastNonBlankColumnNum = j;
                }
            }
        }
        return lastNonBlankColumnNum;
    }

    // Helper method to determine if an entire row is blank
    private static boolean isRowBlank(Row row) {
        if (row == null) return true;
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
    
    // Safely reads cell value based on its type
    private static Object getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return cell.getNumericCellValue();
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case BLANK:
            default:
                return ""; // Return empty string for blank/unsupported cells
        }
    }
}