package com.spring.board.service.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Calendar;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.spring.board.service.CalendarService;

@Service
public class CalendarServiceImpl implements CalendarService{

	@Override
	public byte[] createCalendar(String yyyyMM) {

		
		String targetYear = yyyyMM.substring(0,4);
		String targetMonth = yyyyMM.substring(4);
				
		int[] target = {Integer.parseInt(targetYear), Integer.parseInt(targetMonth)};
		
		String formPath = "C:/github/dev-internship-tasks/dev-internship-tasks/etreessystem/calender/form.xlsx";
		
		int rowSize = 4;
		int colSize = 3;
		CellStyle[][] styleGrid = new CellStyle[rowSize][colSize];
		
		byte[] formBytes = null;
		FileInputStream formFile = null;
		ByteArrayOutputStream formBuffer = new ByteArrayOutputStream();
		try {
			formFile = new FileInputStream(formPath);
			byte[] buffer = new byte[8192];
			int read;
			while ((read = formFile.read(buffer)) != -1) {
				formBuffer.write(buffer, 0, read);
			}
			formBytes = formBuffer.toByteArray();
		} catch (IOException e) {
			throw new RuntimeException("form.xlsx 읽기 실패: " + formPath, e);
		} finally {
			if (formFile != null) {
				try {
					formFile.close();
				} catch (IOException ignore) {
				}
			}
		}

		Workbook workbook;
		try {
			workbook = new XSSFWorkbook(new ByteArrayInputStream(formBytes));
		} catch (Exception e) {
			throw new RuntimeException("form.xlsx 로드 실패: " + formPath, e);
		}

		Sheet formSheet = workbook.getSheetAt(0);
		
		int srcStartRow = 2;
		int srcStartCol = 1;
		
		for (int r = 0; r < rowSize; r++) {
			Row row = formSheet.getRow(srcStartRow + r);
			for (int c = 0; c < colSize; c++) {
				Cell srcCell = (row != null) ? row.getCell(srcStartCol + c) : null;
				styleGrid[r][c] = (srcCell != null && srcCell.getCellStyle() != null)
						? srcCell.getCellStyle()
						: workbook.createCellStyle();
			}
		}
		
		Calendar cal = Calendar.getInstance();
		cal.set(target[0], target[1] - 1, 1);	// 파람: 목표년도, 목표월(calendar는 0~11을 인식하므로 -1을 해줘야 한다.), 1일
		
		cal.setFirstDayOfWeek(Calendar.MONDAY);
		cal.setMinimalDaysInFirstWeek(1);
		
		int lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);		// 몇 일까지?
		int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
		int maxWeeks = cal.getActualMaximum(Calendar.WEEK_OF_MONTH);	// 몇 주차까지?
		
		// 엑셀 파일 생성하기
		Sheet sheet = workbook.createSheet(yyyyMM);
		
		// 목표 년도와 월을 그림
		Row firstRow = sheet.createRow(0);
		firstRow.createCell(1).setCellValue(target[0]+"년");
		firstRow.createCell(2).setCellValue(target[1]+"월");
		
		
		// 요일들을 체크
		Row secondRow = sheet.createRow(1);
		String[] dayOfWeek = {"월", "화", "수", "목", "금", "토", "일"};
				
		for (int i = (colSize - 1); i < (colSize * 7); i += colSize) {
			Cell cell = secondRow.createCell(i);
			cell.setCellValue(dayOfWeek[i / colSize]);
		}
		
		Cell[][] cellGrid = new Cell[maxWeeks][7];
		
		int startRow = 2;
		for (int week = 0; week < maxWeeks; week++) {
			for (int i = 0; i < rowSize; i++) {
				Row row = sheet.createRow(startRow + (week * rowSize) + i);
				for (int j = 0; j < colSize * 7; j++) {
					Cell cell = row.createCell(j);
					cell.setCellStyle(styleGrid[i][j % colSize]);
					
					if (j % colSize == colSize - 1 && i == 0) {
						cellGrid[week][j / colSize] = cell;
					}
				}
			}
		}
		
		int r = 0;
		int c = firstDayOfWeek-2;
		if (c < 0) {
			c = 6;
		}
		
		for (int day = 1; day <= lastDay; day++) {
			Cell cell = cellGrid[r][c];
			cell.setCellValue(day);		
			
			if (c == 5 || c == 6) {
				CellStyle dayStyle = workbook.createCellStyle();
				dayStyle.cloneStyleFrom(cell.getCellStyle());	// 같은 워크북이라 정상 동작

				Font dayFont = workbook.createFont();
				Font baseFont = workbook.getFontAt(dayStyle.getFontIndex());
				dayFont.setFontName(baseFont.getFontName());
				dayFont.setFontHeight(baseFont.getFontHeight());
				dayFont.setBoldweight(baseFont.getBoldweight());
				dayFont.setItalic(baseFont.getItalic());
				dayFont.setStrikeout(baseFont.getStrikeout());
				dayFont.setUnderline(baseFont.getUnderline());
				dayFont.setColor(c == 5 ? IndexedColors.BLUE.getIndex() : IndexedColors.RED.getIndex());
				dayStyle.setFont(dayFont);
				cell.setCellStyle(dayStyle);
			} 

			c++;
			
			if (c >= 7) {
				c = 0;
				r++;
			}
		}
		
		// 템플릿 시트 제거 (스타일은 워크북 공용 테이블에 남아있어 유지됨)
		workbook.removeSheetAt(workbook.getSheetIndex(formSheet));
		
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		try {
			workbook.write(outputStream);
		} catch (IOException e) {
			throw new RuntimeException("엑셀 쓰기 실패", e);
		}

		
		return outputStream.toByteArray();	
	}
}
