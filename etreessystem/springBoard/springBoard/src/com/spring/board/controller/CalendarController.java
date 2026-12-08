package com.spring.board.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.spring.board.service.CalendarService;


@Controller
public class CalendarController {

	@Autowired
	CalendarService calendarService;
	
	@RequestMapping(value = "/calendar/calendar.do", method = RequestMethod.GET)
	public String calendarPage(Locale locale, Model model) throws Exception {
		return "calendar/calendarDownload";
	}
	
	@RequestMapping(value = "/calendar/download.do", method = RequestMethod.GET)
	public ResponseEntity<byte[]> fileDownload(Locale locale, Model model, 
			@RequestParam String yyyyMM) throws Exception {
		
		byte[] excelFile = calendarService.createCalendar(yyyyMM);
		
		String fileName = yyyyMM + " calendar.xlsx";
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.setContentDispositionFormData("attachment", fileName);
		
		return new ResponseEntity<byte[]>(excelFile, headers, HttpStatus.OK);
	}
	
}
