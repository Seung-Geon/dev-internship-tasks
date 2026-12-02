<%@ page language="java" contentType="text/html; charset=EUC-KR"
    pageEncoding="EUC-KR"%>
<%@include file="/WEB-INF/views/common/common.jsp"%>    
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=EUC-KR">
<title>recruitMain</title>


<script type="text/javascript" charset="UTF-8" src="${pageContext.request.contextPath}/resources/js/recruit-validation.js"></script>
<script type="text/javascript" charset="UTF-8" src="${pageContext.request.contextPath}/resources/js/recruit-form.js"></script>
</head>

<script type="text/javascript">

	var submit;	// 제출 여부
	
	var recruitVo = {
			seq:		"",
			name: 		"",
			birth: 		"",
			gender: 	"",
			phone: 		"",
			email: 		"",
			addr: 		"",
			location: 	"",
			workType: 	"",
			submit: 	"",
			status: 	"",
			_original:	{}
	};
	
	// model에서 계산되서 오는 값이므로 스냅샷 불필요
	var recruitSummary = {
			totalEducationPeriod: "",
			totalCareerPeriod: "",
			expectedSalary: ""
	};

	var educationList = [];
	var careerList = [];
	var certificateList = [];
	
	function readRecruitForm() {
	    return {
	        name:     $j("#name").val(),
	        birth:    $j("#birth").val(),
	        gender:   $j("#gender").val(),
	        phone:    $j("#phone").val(),
	        email:    $j("#email").val(),
	        addr:     $j("#addr").val(),
	        location: $j("#location").val(),
	        workType: $j("#workType").val(),
	        submit:   submit
	    };
	}
	
	function readEducationItem($row) {
	    return {
	        startPeriod: $row.find("input[name^='eduStartPeriod']").val(),
	        endPeriod:   $row.find("input[name^='eduEndPeriod']").val(),
	        division:    $row.find("select[name^='eduDivision']").val(),
	        schoolName:  $row.find("input[name^='eduSchoolName']").val(),
	        location:    $row.find("select[name^='eduLocation']").val(),
	        major:       $row.find("input[name^='eduMajor']").val(),
	        grade:       $row.find("input[name^='eduGrade']").val()
	    };
	}

	function readCareerItem($row) {
	    return {
	        startPeriod: $row.find("input[name^='carStartPeriod']").val(),
	        endPeriod:   $row.find("input[name^='carEndPeriod']").val(),
	        compName:    $row.find("input[name^='carCompName']").val(),
	        task:        $row.find("input[name^='carTask']").val(),
	        location:    $row.find("input[name^='carLocation']").val()
	    };
	}

	function readCertificateItem($row) {
	    return {
	        qualifiName:  $row.find("input[name^='certQualifiName']").val(),
	        acquDate:     $row.find("input[name^='certAcquDate']").val(),
	        organizeName: $row.find("input[name^='certOrganizeName']").val()
	    };
	}

	function syncRows(tableId, list, reader) {
		$j(tableId + " tr:gt(0)").each(function() {
			var $row = $j(this);
			var idx = Number($row.find("input[type='checkbox']").data("index"));
			var item = list[idx];
			
			if(!item || item.status === "D" || item.status === "X") return;
			
			syncItem(item, reader($row));
		});
	}
	
	function syncListFromTable() {
		syncItem(recruitVo, readRecruitForm());
		syncRows("#educationList", educationList, readEducationItem);
		syncRows("#careerList", careerList, readCareerItem);
		syncRows("#certificateList", certificateList, readCertificateItem);
	}
	
	function withPreservedState(mutate) {
		syncListFromTable();	// 현재 입력값 보존
		mutate();
		updatePage();			// 재렌더
	}
	
	function updatePage() {
		// 인적사항 영역
		$j("#name").val(recruitVo.name);
		$j("#name").prop("readonly", true);
		
		$j("#birth").val(recruitVo.birth);
		$j("#gender").val(recruitVo.gender);
		$j("#phone").val(recruitVo.phone);
		$j("#phone").prop("readonly", true);
		
		$j("#email").val(recruitVo.email);
		$j("#addr").val(recruitVo.addr);
		$j("#location").val(recruitVo.location);
		$j("#workType").val(recruitVo.workType);
		submit = recruitVo.submit;
		
		// 요약 영역
		if(!isBlankValue(submit)) {
			$j("#educationSummary").text(recruitSummary.totalEducationPeriod);
			$j("#careerSummary").text(recruitSummary.totalCareerPeriod);
			$j("#expectedSalary").text(recruitSummary.expectedSalary);
			$j("#locationSummary").text(recruitVo.location);
			$j("#workTypeSummary").text(recruitVo.workType);
			
			$j("#recruitSummary").show();
		}
		
		// 학력 영역
		// 아무것도 없으면 빈테이블 추가해주기
		
		var hasActiveEducation = educationList.some(function(it) {return it && it.status !== "D" && it.status !== "X";});
		if (!hasActiveEducation) {
			educationList.push(newEducation());
		} 

		// 일단 테이블을 날리고 시작할까?
		var educationBoxes = $j("#educationList tr:gt(0)");
	    if (educationBoxes.length > 0) {
			educationBoxes.remove();
	    }
		
		for (var i = 0; i < educationList.length; i++) 
		{
			var item = educationList[i];
			
			// 삭제된 행은 넘어가기
			if (item.status === "D" || item.status === "X") {
				continue;
			}
			
			var rowNum = i + 1;
			
			var educationHtml = 
				'<tr>' +
					'<td><input type="checkbox" id="eduChk_' +rowNum + '" data-index=' + i + '></td>' +
					'<td>' +
						'<input type="text" id="eduStartPeriod_' +rowNum + '" name="eduStartPeriod_' +rowNum + '" data-index=' + i + '><br>~<br>' +
						'<input type="text" id="eduEndPeriod_' +rowNum + '" name="eduEndPeriod_' +rowNum + '" data-index=' + i + '>' +
					'</td>' +
					'<td align="center">' +
						'<select id="eduDivision_' +rowNum + '" name="eduDivision_' +rowNum + '" data-index=' + i + '>' +
							'<option value="">미선택</option>' +
							'<option value="졸업">졸업</option>' +
							'<option value="재학">재학</option>' +
							'<option value="중퇴">중퇴</option>' +
						'</select>' +
					'</td>' +
					'<td>' +
						'<input id="eduSchoolName_' +rowNum + '" name="eduSchoolName_' +rowNum + '" type="text" data-index=' + i + '>' +
						'<select id="eduLocation_' +rowNum + '" name="eduLocation_' +rowNum + '" data-index=' + i + '>' +
							'<option value="">미선택</option>' +
							'<option value="서울">서울</option>' +
							'<option value="경기">경기</option>' +
							'<option value="인천">인천</option>' +
							'<option value="부산">부산</option>' +
							'<option value="대구">대구</option>' +
							'<option value="광주">광주</option>' +
							'<option value="대전">대전</option>' +
							'<option value="울산">울산</option>' +
							'<option value="세종">세종</option>' +
							'<option value="강원">강원</option>' +
							'<option value="충북">충북</option>' +
							'<option value="충남">충남</option>' +
							'<option value="전북">전북</option>' +
							'<option value="전남">전남</option>' +
							'<option value="경북">경북</option>' +
							'<option value="경남">경남</option>' +
							'<option value="제주">제주</option>' +
						'</select>' +
					'</td>' +
					'<td><input id="eduMajor_' +rowNum + '" name="eduMajor_' +rowNum + '" type="text" data-index=' + i + '></td>' +
					'<td><input id="eduGrade_' +rowNum + '" name="eduGrade_' +rowNum + '" type="text" data-index=' + i + '></td>' +
				'</tr>';
			
			// 테이블 행 추가
			$j("#educationList").append(educationHtml);
			
			// 추가한 행에 값 넣기
			$j("#eduStartPeriod_" + rowNum).val(item.startPeriod);
			$j("#eduEndPeriod_" + rowNum).val(item.endPeriod);
			$j("#eduDivision_" + rowNum).val(item.division);
			$j("#eduSchoolName_" + rowNum).val(item.schoolName);
			$j("#eduLocation_" + rowNum).val(item.location);
			$j("#eduMajor_" + rowNum).val(item.major);
			$j("#eduGrade_" + rowNum).val(item.grade);
		}
		
		// 경력 영역
		// 아무것도 없으면 빈테이블 추가해주기
		
		var hasActiveCareer = careerList.some(function(it) {return it && it.status !== "D" && it.status !== "X";});
		if(!hasActiveCareer) {
			careerList.push(newCareer());
		}
		
		var careerBoxes = $j("#careerList tr:gt(0)");
		if (careerBoxes.length > 0) {
			careerBoxes.remove();
		}
		
		for (var i = 0; i < careerList.length; i++) {
			var item = careerList[i];
			
			// 삭제된 행은 넘어가기
			if (item.status === "D" || item.status === "X") {
				continue;
			}
			
			var rowNum = i + 1;
			
			
			var careerHtml = 
				'<tr>' +
            		'<td><input id="carChk_' + rowNum + '" type="checkbox" data-index=' + i + '></td>' +
            		'<td>' +
                		'<input type="text" id="carStartPeriod_' + rowNum + '" name="carStartPeriod_' + rowNum + '" data-index=' + i + '><br>~<br>' +
		                '<input type="text" id="carEndPeriod_' + rowNum + '" name="carEndPeriod_' + rowNum + '" data-index=' + i + '>' +
		            '</td>' +
        		    '<td><input type="text" id="carCompName_' + rowNum + '" name="carCompName_' + rowNum + '" data-index=' + i + '></td>' +
            		'<td><input type="text" id="carTask_' + rowNum + '" name="carTask_' + rowNum + '" data-index=' + i + '></td>' +
            		'<td><input type="text" id="carLocation_' + rowNum + '" name="carLocation_' + rowNum + '" data-index=' + i + '></td>' +
        		'</tr>';
			
        	// 테이블에 행 추가
			$j("#careerList").append(careerHtml);
			
			// 추가한 행에 값 넣기
			$j("#carStartPeriod_" + rowNum).val(item.startPeriod);
			$j("#carEndPeriod_" + rowNum).val(item.endPeriod);
			$j("#carCompName_" + rowNum).val(item.compName);
			$j("#carTask_" + rowNum).val(item.task);
			$j("#carLocation_" + rowNum).val(item.location);
			
		}
		
		
		// 자격증 영역
		// 아무것도 없으면 빈테이블 추가해주기
		var hasActiveCertificate = certificateList.some(function(it) {return it && it.status !== "D" && it.status !== "X";});
		if(!hasActiveCertificate) {
			certificateList.push(newCertificate());
		}
		
		var certificateBoxes = $j("#certificateList tr:gt(0)");
		if (certificateBoxes.length > 0) {
			certificateBoxes.remove();
		}
		
		for (var i = 0; i < certificateList.length; i++) {
			var item = certificateList[i];
			
			// 삭제된 행은 넘어가기
			if (item.status === "D" || item.status === "X") {
				continue;
			}
			
			var rowNum = i + 1;
			
			var certificateHtml = 
				'<tr>' +
        			'<td><input id="certChk_'+ rowNum + '" type="checkbox" data-index=' + i + '></td>' +
            		'<td><input id="certQualifiName_'+ rowNum +'" name="certQualifiName_' + rowNum + '" type="text" data-index=' + i + '></td>' +
            		'<td><input id="certAcquDate_' + rowNum + '" name="certAcquDate_' + rowNum + '" type="text" data-index=' + i + '></td>' +
            		'<td><input id="certOrganizeName_' + rowNum + '" name="certOrganizeName_' + rowNum + '" type="text" data-index=' + i + '></td>' +
        		'</tr>';
			
        	// 테이블에 행 추가
			$j("#certificateList").append(certificateHtml);
        	
        	// 추가한 행에 값 넣기
			$j("#certQualifiName_" + rowNum).val(item.qualifiName);
			$j("#certAcquDate_" + rowNum).val(item.acquDate);
			$j("#certOrganizeName_" + rowNum).val(item.organizeName);
        	
		}
		
		
		// submit이 Y이면 모든 input, select 요소에 readOnly, disable걸어서 변경 못하게 만들기
		if (submit === "Y") {
			// 일반 텍스트 입력창을 읽기 전용으로 변경
			$j("input[type='text']").prop("readonly", true);
			
			// 드랍다운, 체크박스, 버튼들 비활성화
			$j("select, input[type='checkbox'], input[type='button']").prop("disabled", true);
		}
	}
	
	function validationRecruitForm() {
		var validRecruitVo = validationRecruitVo(recruitVo);
		if(!validRecruitVo.valid) {
			alert(validRecruitVo.message);
			focusKey(validRecruitVo.focus);
			return false;
		}
			
		var validEducationList = validationEducationList(recruitVo, educationList);
		if(!validEducationList.valid) {
			alert(validEducationList.message);
			focusKey(validEducationList.focus);
			return false;
		}
		
		var validCareerList = validationCareerList(recruitVo, careerList);
		if(!validCareerList.valid) {
			alert(validCareerList.message);
			focusKey(validCareerList.focus);
			return false;
		}
		
		var validCertificateList = validationCertificateList(recruitVo, certificateList);
		if(!validCertificateList.valid) {
			alert(validCertificateList.message);
			focusKey(validCertificateList.focus);
			return false;
		}
		
		return true;
	}
	
	function focusKey(key) {
		if(isBlankValue(key)) {
			return;
		}
		
		$j("#"+key).focus();
	}
	
	function sendRecruit() {
		
		// 현재 입력된 데이터 가져오기 -> 읽어왔던 값과 비교해서 CRUD중 어떤 상태인지 넣기
		//			새로운 값이다 -> C / 기존 값이다 -> R(기본 값이므로 따로 처리X) / 기존과 다르다 -> U / 삭제된 값이다 -> D(하지망 D의 경우 삭제 버튼에서 처리하므로 생각X)
		
		syncListFromTable();	
		
		if(!validationRecruitForm()) {
			return;
		}
		
		var sendData = {
			"recruitVo": toPayload(recruitVo),
			"educationList": buildSubmitList(educationList).map(toPayload),
			"careerList": buildSubmitList(careerList).map(toPayload),
			"certificateList": buildSubmitList(certificateList).map(toPayload)
		};
		
		$j.ajax({
			url: "/recruit/recruitSend.do",
			type: "POST",
			dataType: "JSON",
			contentType: "application/json",
			data : JSON.stringify(sendData),
			success: function(data, textStatus, jqXHR) {			
				
				if(data.success === "Y") {
					if(submit === "Y") {
						alert("제출이 완료되었습니다.");
					} else {
						alert("임시 저장되었습니다.")
					}					
					location.reload();	
				}
				else if(data.success === "NS") {
					alert(data.message);
					location.href = "/recruit/login.do";
				}
				
				else if(data.success === "N") {
					
					var messages = [];
					
					if (data.message) messages.push(data.message);
					if (Array.isArray(data.errorRecruitVo))			messages = messages.concat(data.errorRecruitVo);
					if (Array.isArray(data.errorEducationList))		messages = messages.concat(data.errorEducationList);
					if (Array.isArray(data.errorCareerList))		messages = messages.concat(data.errorCareerList);
					if (Array.isArray(data.errorCertificateList))	messages = messages.concat(data.errorCertificateList);

					alert(messages.join("\n"));
				}
				
			},
			error: function(jqXHR, textStatus, errorThrown) {
			   	alert("실패");
			}
		});		
	}
	$j(document).ready(function(){
		
		$j.ajax({
			url: "/recruit/mainContent.do",
		    dataType: "json",
			type: "POST",
			contentType: "application/json",
			success: function(data, textStatus, jqXHR) {
				
				if (data.success === "N") {
					if(data.message){
						alert(data.message);
					}
					location.href = "/recruit/login.do";
					return;
				}
				
				// 가져온 데이터를 적용하기				
				var info = (data && data.recruit) ? data.recruit : data;

				if (!info) {
					alert("조회된 데이터가 없습니다.");
					return;
				}

				// 들어온 데이터만 업데이트
				recruitVo = stampOriginal(info.recruitVo || recruitVo);
				educationList = (Array.isArray(info.educationList) ? info.educationList : []).map(stampOriginal);
				careerList = (Array.isArray(info.careerList) ? info.careerList : []).map(stampOriginal);
				certificateList = (Array.isArray(info.certificateList) ? info.certificateList : []).map(stampOriginal);
				
				
				var totalEducationPeriod = info.totalEducationPeriod != null ? info.totalEducationPeriod : "";
				var totalCareerPeriod = info.totalCareerPeriod != null ? info.totalCareerPeriod : "";
				var expectedSalary = info.expectedSalary != null ? info.expectedSalary : "";
				
				recruitSummary = {
					totalEducationPeriod: totalEducationPeriod,
					totalCareerPeriod: totalCareerPeriod,
					expectedSalary: expectedSalary
				};
				
				// 들어온 데이터를 바탕으로 페이지 업데이트
				updatePage();
			},
			error: function() {
				alert("실패");
			}
			
		});

		// 학려 버튼
		$j("#addEducation").on("click", function() {
			withPreservedState(function() {
				educationList.push(newEducation());
			});
		});
		
		$j("#removeEducation").on("click", function() {
			var checkedBoxes = $j("#educationList input[type='checkbox']:checked");
			
			if(checkedBoxes.length === 0) {
				alert("삭제할 항목을 선택해 주세요.");
				return;
			}
			
			withPreservedState(function() {
				checkedBoxes.each(function() {
					var item = educationList[Number($j(this).data("index"))];
					if (!item) return;
					item.status = item.status === "C" ? "X" : "D";
				});
			});
		});
		
		//  경력 추가 버튼
		$j("#addCareer").on("click", function() {
			withPreservedState(function() {
				careerList.push(newCareer());
			});
		});

		// 경력 삭제 버튼
		$j("#removeCareer").on("click", function() {
		    var checkedBoxes = $j("#careerList input[type='checkbox']:checked");
		    
		    if (checkedBoxes.length === 0) {
		        alert("삭제할 경력 항목을 선택해 주세요.");
		        return;
		    }
			
			withPreservedState(function() {
				checkedBoxes.each(function() {
					var item = careerList[Number($j(this).data("index"))];
					if (!item) return;
					item.status = item.status === "C" ? "X" : "D";
				});
			});

			
		});
		
		
		$j("#addCertificate").on("click", function() {
			withPreservedState(function() {
				certificateList.push(newCertificate());
			});
		});

		// 경력 삭제 버튼
		$j("#removeCertificate").on("click", function() {
		    var checkedBoxes = $j("#certificateList input[type='checkbox']:checked");
		    
		    if (checkedBoxes.length === 0) {
		        alert("삭제할 경력 항목을 선택해 주세요.");
		        return;
		    }

			withPreservedState(function() {
				checkedBoxes.each(function() {
					var item = certificateList[Number($j(this).data("index"))];
					if (!item) return;
					item.status = item.status === "C" ? "X" : "D";
				});
			});
		});
		
		
		
		// 저장 버튼
		$j("#saveBtn").on("click", function() {
			
			submit = "N";
			sendRecruit();
		});
		
		// 제출 버튼
		$j("#submitBtn").on("click", function() {
			
			submit = "Y";
			sendRecruit();
		});
	});

</script>
<body>
	<div align="center">
		<h1>입사 지원서</h1>
	</div>
	
	<table align="center" border="1" width="98%"> <tr><td>	
		<table align="center" border="1" id="recruitVo">
			<tr>
				<td align="center">이름</td>
				<td><input id="name" name="name" type="text" value="${recruit.recruitVo.name}"></td>
				<td align="center">생년월일</td>
				<td><input id="birth" name="birth" type="text" value="${recruit.recruitVo.birth}"></td>
			</tr>
			<tr>
				<td align="center">성별</td>
				<td>
					<select id="gender" name="gender">
						<option value="" selected>미선택</option>
						<option value="남성">남성</option>
						<option value="여성">여성</option>
					</select>
				</td>
				<td align="center">연락처</td>
				<td><input id="phone" name="phone" type="text" value="${recruit.recruitVo.phone}"></td>
			</tr>
			<tr>
				<td align="center">email</td>
				<td><input id="email" name="email" type="text"></td>
				<td align="center">주소</td>
				<td><input id="addr" name="addr" type="text"></td>
			</tr>
			<tr>
				<td align="center">희망근무지</td>
				<td>
					<select id="location" name="location">
						<option value="">미선택</option>
						<option value="전국">전국</option>
						<option value="서울">서울</option>
						<option value="경기">경기</option>
						<option value="인천">인천</option>
						<option value="부산">부산</option>
						<option value="대구">대구</option>
						<option value="광주">광주</option>
						<option value="대전">대전</option>
						<option value="울산">울산</option>
						<option value="세종">세종</option>
						<option value="강원">강원</option>
						<option value="충북">충북</option>
						<option value="충남">충남</option>
						<option value="전북">전북</option>
						<option value="전남">전남</option>
						<option value="경북">경북</option>
						<option value="경남">경남</option>
						<option value="제주">제주</option>
					</select>
				</td>
				<td align="center">근무형태</td>
				<td>
					<select id="workType" name="workType">
						<option value="">미선택</option>
						<option value="정규직">정규직</option>
						<option value="계약직">계약직</option>
					</select>
				</td>
			</tr>
		</table>
		<table id="recruitSummary" border="1" align="center" style="display:none;">
			<tr>
				<td align="center" width="181">학력사항</td>
				<td align="center" width="181">경력사항</td>
				<td align="center" width="181">희망연봉</td>
				<td align="center" width="181">희망근무지/근무형태</td>
			</tr>		
			<tr>
				<td id = "educationSummary"></td>
				<td id = "careerSummary"></td>
				<td id = "expectedSalary"></td>
				<td><span id="locationSummary"></span><br><span id="workTypeSummary"></span></td>
			</tr>
		</table>
		<div class="education">
			<h2>학력</h2>
			<div align="right">
				<input id="addEducation" type="button" value="추가">
				<input id="removeEducation" type="button" value="삭제">	
			</div>
			
			<table align='center' border="1" id="educationList">
				<tr>
					<td width="24"></td>
					<td align="center" width="181">재학기간</td>
					<td align="center" width="53">구분</td>
					<td align="center" width="181">학교명(소재지)</td>
					<td align="center" width="181">전공</td>
					<td align="center" width="181">학점</td>
				</tr>

			</table>
		</div>
	
		<div class="career">
			<h2>경력</h2>
			<div align="right">
				<input id="addCareer" type="button" value="추가">
				<input id="removeCareer" type="button" value="삭제">	
			</div>
			
			<table align='center' border="1" id="careerList">
				<tr>
					<td width="24"></td>
					<td align="center" width="181">근무기간</td>
					<td align="center" width="181">회사명</td>
					<td align="center" width="181">부서/직급/직책</td>
					<td align="center" width="181">지역</td>
				</tr>
			</table>
		</div>
	
		<div class="cetificate">
			<h2>자격증</h2>
			<div align="right">
				<input id="addCertificate" type="button" value="추가">
				<input id="removeCertificate" type="button" value="삭제">	
			</div>
			
			<table align='center' border="1" id="certificateList">
				<tr>
					<td width="24"></td>
					<td align="center" width="181">자격증명</td>
					<td align="center" width="181">취득일</td>
					<td align="center" width="181">발행처</td>
				</tr>
			</table>
		</div>
	</td></tr></table>
	<div align="center">
		<input id="saveBtn" name="saveBtn" type="button" value="저장">
		<input id="submitBtn" name="submitBtn" type="button" value="제출">
	</div>
</body>
</html>