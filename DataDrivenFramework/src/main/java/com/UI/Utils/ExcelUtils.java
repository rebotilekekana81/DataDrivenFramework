package com.UI.Utils;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ExcelUtils {
    public XSSFWorkbook workbook = null;
    public FileInputStream file = null;
    public XSSFSheet sheet;
    public XSSFRow row;
    public XSSFCell cell;
    private String filePath;

    public ExcelUtils(String filePath) {
        this.filePath = filePath;  // store file path for all operations
        try {
            FileInputStream file = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(file);
            file.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Excel file not found at: " + filePath, e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load Excel file: " + filePath, e);
        }
    }

    public int getRowCount(String sheetName) {
        int sheetIndex = workbook.getSheetIndex(sheetName);

        if (sheetIndex == -1) {
            System.out.println("❌ Sheet not found: " + sheetName);
            return 0;
        }

        System.out.println("✅ Sheet '" + sheetName + "' found at index: " + sheetIndex);
        org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(sheetIndex);

        int totalRows = sheet.getLastRowNum(); // last row index
        int dataRows = totalRows > 0 ? totalRows : 0; // subtract header if present
        System.out.println("📄 Total data rows (excluding header): " + dataRows);

        return dataRows;
    }

    public int getColumnCount(String sheetName) {
        int sheetIndex = workbook.getSheetIndex(sheetName);

        if (sheetIndex == -1) {
            System.out.println("❌ Sheet not found: " + sheetName);
            return -1;
        }

        sheet = workbook.getSheetAt(sheetIndex);
        row = sheet.getRow(0); // usually the header row

        if (row == null) {
            System.out.println("⚠ Sheet is empty: " + sheetName);
            return 0;
        }

        int columnCount = row.getLastCellNum(); // returns number of columns
        System.out.println("✅ Sheet '" + sheetName + "' has " + columnCount + " columns");
        return columnCount;
    }

    public String getCellData(String sheetName, String columnName, int rowNumber) {
        int sheetIndex = workbook.getSheetIndex(sheetName);
        if (sheetIndex == -1) {
            System.out.println("❌ Sheet not found: " + sheetName);
            return null;
        }

        sheet = workbook.getSheetAt(sheetIndex);
        row = sheet.getRow(0);  // header row

        if (row == null) {
            System.out.println("❌ Header row is missing in sheet: " + sheetName);
            return null;
        }

        int columnIndex = -1;
        for (int i = 0; i < row.getLastCellNum(); i++) {
            cell = row.getCell(i);
            if (cell != null && cell.getStringCellValue().trim().equalsIgnoreCase(columnName)) {
                columnIndex = i;
                break;
            }
        }

        if (columnIndex == -1) {
            System.out.println("❌ Column not found: " + columnName);
            return null;
        }

        row = sheet.getRow(rowNumber);
        if (row == null) {
            System.out.println("❌ Row not found: " + rowNumber);
            return null;
        }

        cell = row.getCell(columnIndex);
        if (cell == null) {
            return "";
        }

        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell);
    }

    // ===================== ✅ Overloaded getCellData (by column index) =====================
    public String getCellData(String sheetName, int colNum, int rowNum) {
        try {
            sheet = workbook.getSheet(sheetName);
            if (sheet == null) return "";

            row = sheet.getRow(rowNum);
            if (row == null) return "";

            cell = row.getCell(colNum);
            if (cell == null) return "";

            DataFormatter formatter = new DataFormatter();
            return formatter.formatCellValue(cell);
        } catch (Exception e) {
            return "";
        }
    }

    // ✅ Get entire sheet data as a 2D array (excluding header if you want)
    public Object[][] getSheetDataAsArray(String sheetName, boolean includeHeader) {
        sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new RuntimeException("❌ Sheet not found: " + sheetName);
        }

        int totalRows = sheet.getLastRowNum();
        int totalCols = getColumnCount(sheetName);
        int startRow = includeHeader ? 0 : 1;

        Object[][] data = new Object[totalRows - startRow + 1][totalCols];
        DataFormatter formatter = new DataFormatter();

        for (int i = startRow; i <= totalRows; i++) {
            XSSFRow currentRow = sheet.getRow(i);
            for (int j = 0; j < totalCols; j++) {
                if (currentRow == null) {
                    data[i - startRow][j] = "";
                    continue;
                }
                XSSFCell currentCell = currentRow.getCell(j);
                data[i - startRow][j] = (currentCell == null) ? "" : formatter.formatCellValue(currentCell);
            }
        }
        return data;
    }

    // ===================== Write cell data =====================
    public String setCellData(String sheetName, String columnName, int rowNumber, String value) {
        int sheetIndex = workbook.getSheetIndex(sheetName);
        if (sheetIndex == -1) {
            System.out.println("❌ Sheet not found: " + sheetName);
            return null;
        }

        sheet = workbook.getSheetAt(sheetIndex);

        // find column index from header row
        row = sheet.getRow(0);
        int columnIndex = -1;
        for (int i = 0; i < row.getLastCellNum(); i++) {
            cell = row.getCell(i);
            if (cell != null && cell.getStringCellValue().trim().equalsIgnoreCase(columnName)) {
                columnIndex = i;
                break;
            }
        }

        if (columnIndex == -1) {
            System.out.println("❌ Column not found: " + columnName);
            return null;
        }

        // get or create row
        row = sheet.getRow(rowNumber);
        if (row == null) {
            row = sheet.createRow(rowNumber);
        }

        // get or create cell
        cell = row.getCell(columnIndex);
        if (cell == null) {
            cell = row.createCell(columnIndex);
        }

        // clear and write
        cell.setCellValue("");
        cell.setCellValue(value);

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write data to Excel file: " + filePath, e);
        }

        return value;
    }
}
