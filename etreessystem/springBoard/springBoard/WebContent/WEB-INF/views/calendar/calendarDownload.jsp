<%@ page language="java" contentType="text/html; charset=EUC-KR"
    pageEncoding="EUC-KR"%>
<%@include file="/WEB-INF/views/common/common.jsp"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=EUC-KR">
<title>calendar</title>
</head>
<script>

	const YEAR_STEP = 50;

	$j(document).ready(function(){
		var today = new Date();
		var curYear = today.getFullYear();
		var curMonth = today.getMonth() + 1;
		
		var $year = $j("#year-select");
		for (var y=curYear+YEAR_STEP; y >= curYear-YEAR_STEP; y--) {
			$year.append('<option value=\"' + y + '\">' + y + '</option>');
		}
		
		var $month = $j("#month-select");
		for (var m = 1; m <= 12; m++) {
			$month.append('<option value=\"' + m + '\">' + m + '</option>');
		}
		
		$year.val(curYear).prop("selected", true);
		$month.val(curMonth).prop("selected", true);
		
		$j("#submitBtn").on("click", function() {
			var year = Number($j("#year-select").val());
			var month = Number($j("#month-select").val());
			
			var yyyyMM = year * 100 + month;
			
			location.href = "/calendar/download.do?yyyyMM=" + yyyyMM;
			
		})
	});
</script>
<body>
	<span>top</span>
	<div align="center">
		<select id="year-select">
		</select>
		<select id="month-select">
		</select>
		<input id="submitBtn" type="button" value="달력 엑셀 출력">
	</div>
	<span>bottom</span>
</body>
</html>