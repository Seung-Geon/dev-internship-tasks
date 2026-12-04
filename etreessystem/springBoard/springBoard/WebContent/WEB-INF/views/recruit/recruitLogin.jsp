<%@ page language="java" contentType="text/html; charset=EUC-KR"
    pageEncoding="EUC-KR"%>
<%@include file="/WEB-INF/views/common/common.jsp"%>    
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=EUC-KR">
<title>recruitLogin</title>
</head>
<script type="text/javascript">

	$j(document).ready(function(){
		$j("#submitBtn").on("click",function() {
			// 폼을 모두 채웠는지 확인하는 로직 추가 필요!!
			$j("#submitBtn").prop("disabled", true);
			
			var nameVal = $j("#name").val().trim();
			var phoneVal = $j("#phone").val().trim();
			var phoneRegex = /^010-?\d{4}-?\d{4}$/;
			
			if(nameVal === undefined || nameVal === null || nameVal === "") {
				alert("이름을 입력해주세요.");
				$j("#name").focus();
				
				$j("#submitBtn").prop("disabled", false);
				
				return false;
			}
			
			if(phoneVal === undefined || phoneVal === null || phoneVal === "") {
				alert("연락처를 입력해주세요.");
				$j("#phone").focus();
				
				$j("#submitBtn").prop("disabled", false);
				
				return false;
			}
			
			var parts = phoneVal.split("-");
			if (parts.length === 1) {
				parts[0] = phoneVal.substring(0,3);
				parts[1] = phoneVal.substring(3,7);
				parts[2] = phoneVal.substring(7);
			}
			if (!phoneRegex.test(phoneVal)) {
				
				var reasons = [];
				
				if (parts[0] !== "010") {
					reasons.push("연락처는 '010'으로 시작해야합니다. (현재값: " + parts[0] + ")");
				}
				
				if (!/^\d{4}$/.test(parts[1])) {
					reasons.push("연락처의 중간자리는 4자리의 숫자로만 이루어져야 합니다.(현재값: " + parts[1] + ")")
				}
				if (!/^\d{4}$/.test(parts[2])) {
					reasons.push("연락처의 끝자리는 4자리의 숫자로만 이루어져야 합니다.(현재값: " + parts[2] + ")")					
				}
				
				alert("휴대폰번호는 '01012345678' 또는 '010-1234-5678'로 입력해주세요.\n 현재 입력값: " + phoneVal + "\n-" + reasons.join("\n-"));
				$j("#phone").focus();
				
				$j("#submitBtn").prop("disabled", false);
				
				return false;
			}
			
			
			$j.ajax({
				url: "/recruit/recruitSession.do",
			    dataType: "json",
				type: "POST",
				contentType: "application/json",
				data: JSON.stringify({
					"name": nameVal,
					"phone": phoneVal
				}),
				success: function(data, textStatus, jqXHR) {
					
					if (data.success === "Y") {
						console.log("이름, 전화번호 세션 저장")
						location.href="/recruit/main.do"
					} else {
						alert(data.message);
						$j("#submitBtn").prop("disabled", false);
					}
					
					
				},
				error: function(jqXHR, textStatus, errorThrown) {
			    	alert("실패");
					$j("#submitBtn").prop("disabled", false);
				}				
			});
			
			
		});
	});
	

</script>
<body>
	<table align="center" border="1">
		<tr><td>
			<table class="loginForm" border="1">
				<tr>
					<td>이름</td>
					<td><input id="name" name="name" type="text"></td>
				</tr>
				<tr>
					<td>휴대폰번호</td>
					<td><input 	id="phone" name="phone" type="text" placeholder="-없이 입력해주세요"></td>
				</tr>
			</table>
		</td></tr>
		<tr>
			<td align="center"><input id="submitBtn" type="button" value="입사지원"></td>
		</tr>
	</table>
</body>
</html>