package com.test.DataProvider;

import org.apache.poi.ss.usermodel.*;
import org.testng.annotations.DataProvider;

import java.io.FileInputStream;
import java.util.*;

public class ExcelDataProvider {

    @DataProvider(name = "excelData")
    public static Object[][] getExcelData() {
        String excelPath = "TestData/myData.xlsx"; // relative path
        String sheetName = "quotes"; // your sheet name

        List<Map<String, String>> dataList = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(excelPath);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new RuntimeException("Sheet '" + sheetName + "' not found in Excel file!");
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new RuntimeException("Header row is missing in sheet: " + sheetName);
            }

            int numCols = headerRow.getLastCellNum();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) { // start from 1 to skip header
                Row row = sheet.getRow(i);
                if (row == null) continue; // skip completely empty row

                Map<String, String> rowData = new HashMap<>();
                boolean skipRow = false;

                for (int j = 0; j < numCols; j++) {
                    Cell headerCell = headerRow.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);

                    String header = headerCell.getStringCellValue().trim();
                    String value = "";

                    if (cell.getCellType() == CellType.STRING) {
                        value = cell.getStringCellValue().trim();
                    } else if (cell.getCellType() == CellType.NUMERIC) {
                        value = String.valueOf((int) cell.getNumericCellValue());
                    } else if (cell.getCellType() == CellType.BOOLEAN) {
                        value = String.valueOf(cell.getBooleanCellValue());
                    }

                    rowData.put(header, value);

                    // Check for RunMe column
                    if (header.equalsIgnoreCase("RunMe")) {
                        if (value.isEmpty() || value.equalsIgnoreCase("No")) {
                            skipRow = true;
                        }
                    }
                }

                if (!skipRow) {
                    dataList.add(rowData);
                } else {
                    System.out.println("⚠ Skipping row " + (i + 1) + " due to RunMe=" + rowData.get("RunMe"));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel file", e);
        }

        // Convert List<Map> to Object[][]
        Object[][] dataArray = new Object[dataList.size()][1];
        for (int i = 0; i < dataList.size(); i++) {
            dataArray[i][0] = dataList.get(i);
        }

        return dataArray;
    }
}
