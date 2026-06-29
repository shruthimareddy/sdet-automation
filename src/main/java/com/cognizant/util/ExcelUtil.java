package com.cognizant.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ExcelUtil implements FrameworkConstants {
	public File abspath=new File(EXCEL_PATH);
	public Workbook workbook = null;

	public String readAnyDataFromExcelInString(String sheetName,int rowNum,int cellNum) {
		File abspath=new File(EXCEL_PATH);
		Workbook workbook = null;
		try {
			FileInputStream fis=new FileInputStream(abspath);
			workbook = WorkbookFactory.create(fis);
		} catch (EncryptedDocumentException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return workbook.getSheet(sheetName).getRow(rowNum).getCell(cellNum).toString();
	}

	public String[][] getMultipleData(String sheetName) {
		try {
			FileInputStream fis=new FileInputStream(abspath);
			workbook = WorkbookFactory.create(fis);
		} catch (EncryptedDocumentException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		int phyRowCount = workbook.getSheet(sheetName).getPhysicalNumberOfRows();
		int phyCellCount = workbook.getSheet(sheetName).getRow(0).getPhysicalNumberOfCells();

		String[][] sarr = new String[phyRowCount][phyCellCount];

		for(int i=0;i<phyRowCount;i++) {
			for(int j=0;j<phyCellCount;j++) {
				sarr[i][j]=workbook.getSheet(sheetName).getRow(i).getCell(j).getStringCellValue();
			}
		}
		return sarr;
	}
}

