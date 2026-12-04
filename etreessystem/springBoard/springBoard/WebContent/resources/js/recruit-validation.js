
/**
 * 파라미터의 값들을 검증하는 메소드입니다.
 * 
 * valid가 true인 경우 message는 ""로 빈문자열을 반환합니다.
 * focus를 지정하기 어려울 때는 ""로 빈 문자열을 반환합니다. (ex: 파라미터 자체가 빈 경우, submit 검증)
 * 																submit은 버튼을 누르면 자동 입력
 * retur값 설명
 * 	valid: true/false		: 검증 성공 유무
 * 	message: ""				: 검증 실패 사유
 * 	focus: ""				: false가 난 부분을 지정
 * 
 * 
 * @param {Object} recruitVo
 * @param {string} recruitVo.name
 * @param {string} recruitVo.birth
 * @param {string} recruitVo.gender
 * @param {string} recruitVo.phone
 * @param {string} recruitVo.email
 * @param {string} recruitVo.location
 * @param {string} recruitVo.addr
 * @param {string} recruitVo.workType
 * @param {string} recruitVo.submit
 * @returns {{ valid: boolean, message: string, focus: string }}
 */
function validationRecruitVo(recruitVo) {
	
	// 파라미터가 존재하지 않으면 false
	if(recruitVo === undefined || recruitVo === null) {
		return {
			valid: false, 
			message: "인적사항이 존재하지 않습니다.",
			focus: "name"
		};
	}
	
	var name 		= recruitVo.name 		!= null ? String(recruitVo.name).trim() 	: ""; 
	var birth 		= recruitVo.birth 		!= null ? String(recruitVo.birth).trim() 	: "";
	var gender 		= recruitVo.gender 		!= null ? String(recruitVo.gender).trim() 	: "";
	var phone 		= recruitVo.phone 		!= null ? String(recruitVo.phone).trim() 	: "";
	var email 		= recruitVo.email 		!= null ? String(recruitVo.email).trim() 	: "";
	var addr 		= recruitVo.addr 		!= null ? String(recruitVo.addr).trim() 	: "";
	var location 	= recruitVo.location 	!= null ? String(recruitVo.location).trim() : "";
	var workType 	= recruitVo.workType 	!= null ? String(recruitVo.workType).trim() : "";
	var submit 		= recruitVo.submit 		!= null ? String(recruitVo.submit).trim() 	: "";
		
	// 이름 ------------------------------------------------
	if(isBlankValue(name)) {
		return {
			valid: false, 
			message:"이름이 입력되지 않았습니다.", 
			focus: "name"
		};
	}
	var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
	if (jamoRegex.test(name)) {
		return {
			valid: false,
			message: "이름에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
			focus: "name"
		};
	}
	
	var nameRegex = /^[가-힣a-zA-Z ]+$/;
	if(!nameRegex.test(name)) {
		return {
			valid: false, 
			message:"이름은 한글 또는 영어로만 작성해주세요(공백 가능)", 
			focus:"name"
		};
	}
		
	// 생년월일 ------------------------------------------------		
	if(isBlankValue(birth)) {
		return {
			valid: false, 
			message:"생년월일이 입력되지 않았습니다.", 
			focus: "birth"};
	}
	var validBirth = isValidBirth(birth);
	if(!validBirth.valid) {
		return {
			valid: false, 
			message: validBirth.message, 
			focus: "birth"
		};
	}
	
	// 성별
	if(isBlankValue(gender)) {
		return {
			valid: false, 
			message:"성별이 선택되지 않았습니다.", 
			focus: "gender"
		};
	}
	
	if (gender !== "남성" && gender !== "여성") {
		return {
			valid: false, 
			message:"성별은 '남성' 또는 '여성'으로만 입력해주세요.", 
			focus: "gender"
		};
	}
	
	// 연락처
	if(isBlankValue(phone)) {
		return {
			valid: false, 
			message:"연락처가 입력되지 않았습니다.", 
			focus: "phone"
		};
	}
	//var phoneRegex = /^\d{11}$/;
	var phoneRegex = /^010-?\d{4}-?\d{4}$/;
	if(!phoneRegex.test(phone)) {
		return {
			valid: false, 
			message:"연락처는 '01012345678' 또는 '010-1234-5678'로 입력해주세요", 
			focus:"phone"
		};
	}
	
	// email
	if(isBlankValue(email)) {
		return {
			valid: false, 
			message:"email이 입력되지 않았습니다.", 
			focus: "email"
		};
	}
	
	var emailRegex = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/
	if (!emailRegex.test(email)) {
		return {
			valid: false,
			message: "email의 ID는 영문과 숫자, 특수문자('.', '_', '%', '+', '-')로 입력해주세요.(ex: test@test.com) ",
			focus: "email"
		};
	}	
	
	// 주소
	if(isBlankValue(addr)) {
		return {
			valid: false, 
			message:"주소가 입력되지 않았습니다.", 
			focus: "addr"
		};
	}
	var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
	if (jamoRegex.test(addr)) {
		return {
			valid: false,
			message: "주소에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
			focus: "addr"
		};
	}
	
	var addrRegex = /^[가-힣a-zA-Z][가-힣a-zA-Z0-9-,(). ]+$/;
	if(!addrRegex.test(addr)) {
		return {
			valid: false,
			message: "주소는 한글, 영문, 숫자, 특수문자(',', '-', '(', ')', '.', ' ')이 들어갈 수 있습니다.(시작은 한글 또는 영어로 시작해야합니다.)",
			focus: "addr"
		};
	}
	
	// 희망근무지
	if(isBlankValue(location)) {
		return {
			valid: false, 
			message:"희망근무지가 선택되지 않았습니다.", 
			focus: "location"
		};
	}
	
	var validLocations = [
	  "전국", "서울", "경기", "인천", "부산", "대구", "광주", "대전",
	  "울산", "세종", "강원", "충북", "충남", "전북", "전남", "경북", "경남", "제주"
	];
	if (validLocations.indexOf(location) === -1) {
		return {
			valid: false,
			message: "희망근무지 선택지 외의 입력이 들어왔습니다.",
			focus: "location"
		}
	}
	
	
	// 근무형태
	if(isBlankValue(workType)) {
		return {
			valid: false, 
			message:"근무형태가 선택되지 않았습니다.", 
			focus: "workType"
		};
	}	
	if (workType !== "정규직" && workType !== "계약직") {
		return {
			valid: false,
			message: "근무 형태는 정규직 또는 계약직만 가능합니다.",
			focus: "workType"
		};
	}
	
	// 제출
	if(isBlankValue(submit)) {
		return {
			valid: false,
			message: "제출이 공란입니다. 저장 또는 제출 버튼을 눌러주세요.",
			focus: "saveBtn"
		};
	}
	if (submit !== "Y" && submit !== "N") {
		return {
			valid: false,
			message: "제출은 'Y' 또는 'N'만 가능합니다.",
			focus: "saveBtn"
		};
	}
	
	return {
		valid: true,
		message: "",
		focus: ""
	};	
}

// yyyyMMdd의 유효성 검증
function isValidBirth(birthStr) {
	
	var birthStrArr = birthStr.split(".");
	
	if (birthStrArr.length === 1) {
		if(birthStr.length !== 8) {
			
			var year = birthStr.substring(0, 4);
			var month = birthStr.substring(4, 6);
			var day = birthStr.substring(6)
			
			return {
				valid: false,
				message: "생일 입력이 잘못되었습니다. \n- 년: " + year +"\n- 월: "+ month +"\n- 일: " + day
			};
		}
	} else if (birthStrArr.length === 3) {
		
		if(birthStrArr[0].length !== 4) {
			return {
				valid: false,
				message: "생일 입력이 잘못되었습니다.\n태어난 년도를 4자리 숫자로 입력해주세요.\n현재 입력값:" + birthStrArr[0]
			};
		}
		
		if(birthStrArr[1].length !== 2) {
			return {
				valid: false,
				message: "생일 입력이 잘못되었습니다.\n태어난 월은 2자리 숫자로 입력해주세요. \n현재 입력값: " +birthStrArr[1]
			};			
		}
		
		if(birthStrArr[2].length !== 2) {
			return {
				valid: false,
				message: "생일 입력이 잘못되었습니다.\n태어난 일은 2자리 숫자로 입력해주세요. \n현재 입력값: " +birthStrArr[2]
			};			
		}
	} else {
		return {
			valid: false,
			message: "생년월일의 형식은 yyyyMMdd 또는 yyyy.MM.dd입니다. \n(현재: " + birthStrArr.join(" ") + ")"
		}
	}
	
	var digits = birthStr.replace(/\./g, "");
	
	if (!/^\d{8}$/.test(digits)) {
		return {
			valid: false,
			message: "생년월일은 숫자만 입력해주세요. (현재: " + birthStr + ")"
		};
	}
	
	
	var year = parseInt(digits.substring(0, 4), 10);
	var month = parseInt(digits.substring(4, 6), 10);
	var day = parseInt(digits .substring(6, 8), 10);
	
	var reasons = [];
	if (year < 1900 || year > 2999) {
		reasons.push("년도: 1900 ~ 2999년만 가능합니다. (현재: " + year + ")")
	}
	if (month < 1 || month > 12) {
		reasons.push("월: 01~12만 가능합니다. (현재: " + digits.substring(4, 6) + ")");
	}
	if (day < 1 || day > 31) {
		reasons.push("일: 01~31일만 가능합니다. (현재: " + digits.substring(6, 8) + ")");
	}
	
	if(reasons.length > 0) {
		return {
			valid: false,
			message: "생년월일 입력이 올바르지 않습니다.\n- " + reasons.join("\n- ") + "\n입력값: " + birthStr
		}
	}
	
	
	var date = new Date(year, month - 1, day);
	
	var valid = (date.getFullYear() === year && date.getMonth() === month - 1 && date.getDate() === day);
	if(!valid) {
		var lastDay = new Date(year, month, 0).getDate();
		return {
			valid: false, 
			message: year + "년 " + month + "월은 " + lastDay + "일까지만 존재합니다.\n"
				+ "입력값 " + birthStr + "은(는) 실존하지 않는 날짜입니다.\n"
				+ "현재 입력값: " + day + "일"
		};
	}
	
	var now = new Date();
	var today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
	
	if(date > today) {
		var mm = String(today.getMonth() + 1);
		var dd = String(today.getDate());
		if (mm.length === 1) t = "0" + mm;
		if (dd.length === 1) d = "0" + dd;
		return {
			valid: false, 
			message: birthStr + "은(는) 미래 날짜입니다.\n"
				+ "오늘(" + today.getFullYear() + "." + mm + "." + dd + ") 이전의 날짜를 입력해주세요."
		};
	}
	
	return {
		valid: true, 
		message: ""
	};
}

/**
 * 학력 목록을 검증합니다.
 * 
* @param {Array<Object>} educationList
* @param {string} education.startPeriod
* @param {string} education.endPeriod
* @param {string} education.division
* @param {string} education.schoolName
* @param {string} education.location
* @param {string} education.major
* @param {string} education.grade
* @param {string} education.status CRUD 중 하나 해당 행의 작업을 표시
* @returns {{ valid: boolean, message: string, focus: string }}
 */
function validationEducationList(recruitVo, educationList, schoolLevel) {
	if (!Array.isArray(educationList)) {
		return {
			valid: false,
			message: "학력 목록 데이터가 올바르지 않습니다.",
			focus: ""
		};
	}
	
	// 학력 최소 1개 필수 입력 확인	
	var activeCount = 0;
	for (var i = 0; i < educationList.length; i++) {
		
		var item = educationList[i];
		
		if (!item) {
			continue;
		}
		
		if (educationList[i].status === "D" && educationList[i].status === "X") {
			continue;
		}
		
		if(isBlankEducationRow(item)) {
			continue;
		}
		
		activeCount++;
	}

	if (activeCount === 0) {
		return {
			valid: false,
			message: "학력 정보를 1개 이상 입력해주세요",
			focus: "eduStartPeriod_1"
		};
	}
	
	// period 값들이 birth보다 앞설수 없게 하기 위해 가져옴
	var birth = recruitVo.birth;
	
	// 학력 정보들의 기간들이 겹치지 않도록 해얗 한다. -> 일단 학력 정보들의 기간들을 담을 Array를 만들어서 반복마다 담아두고 마지막에 함수를 졸리자
	var periods = [];
	
	for (var i = 0; i < educationList.length; i++) {
		var item = educationList[i];
		if (!item) { 
			continue; 
		}
		
		if (item.status === "D" || item.status === "X") {
			continue;
		}

		if (isBlankEducationRow(item)) {
			continue;
		}
				
		var rowNum = i + 1;
		
		var startPeriod = item.startPeriod	!= null ? String(item.startPeriod).trim() 	: "";
		var endPeriod 	= item.endPeriod	!= null ? String(item.endPeriod).trim() 	: "";
		var division 	= item.division		!= null ? String(item.division).trim() 		: "";
		var schoolName 	= item.schoolName	!= null ? String(item.schoolName).trim() 	: "";
		var location 	= item.location		!= null ? String(item.location).trim() 		: "";
		var major 		= item.major		!= null ? String(item.major).trim() 		: "";
		var grade 		= item.grade		!= null ? String(item.grade).trim() 		: "";
		
		
		periods.push({
			start: toYearMonthNumber(startPeriod),
			end: toYearMonthNumber(endPeriod),
			rowNum: rowNum
		})
		
		// 입학일
		if(isBlankValue(startPeriod)) {
			return {
				valid: false,
				message: "입학일을 입력해주세요",
				focus: "eduStartPeriod_" + rowNum		
			}
		}
		var validStartPeriod = isValidYearMonth(startPeriod, false);
		if(!validStartPeriod.valid) {
			return {
				valid: false,
				message: "입학일의 " + validStartPeriod.message,
				focus: "eduStartPeriod_" + rowNum
			}
		}
		
		var validBirthStartPeriod = isValidPeriodOrder(birth, startPeriod);
		if(!validBirthStartPeriod.valid) {
			return {
				valid: false,
				message: "입학일이 지원자의 생일보다 빠르거나 같을 수 없습니다.",
				focus: "eduStartPeriod_" + rowNum
			}
		}
		
		// 졸업(퇴학)일
		if(isBlankValue(endPeriod)) {
			return {
				valid: false,
				message: "졸업(또는 졸업예정/중퇴)일을 입력해주세요",
				focus: "eduEndPeriod_" + rowNum
			};
		}
		
		var checkDivision = division === "재학" ? true : false;
		var validEndPeriod = isValidYearMonth(endPeriod, checkDivision);
		if(!validEndPeriod.valid) {
			return {
				valid: false,
				message: "졸업(졸업예정/중퇴)일의 " + validEndPeriod.message,
				focus: "eduEndPeriod_" + rowNum
			};
		}
		
		// 재학 중이면 endPeriod에 과거의 값이 들어가면 안된다.
		if(checkDivision) {
			var ymNum = toYearMonthNumber(endPeriod);
			var now = new Date();
			var currentYmNum = now.getFullYear() * 100 + (now.getMonth() + 1);
			
			if (ymNum < currentYmNum) {
				return {
					valid: false,
					message: "재학중인 학교의 종료일은 과거가 될 수 없습니다. 졸업 예정일을 입력해주세요.",
					focus: "eduEndPeriod_" + rowNum
				};
			}
			
		}
		
		// 입학 졸업 역전 확인
		var validPeriodOrder = isValidPeriodOrder(startPeriod, endPeriod);
		if (!validPeriodOrder.valid) {
			return {
				valid: false,
				message: validPeriodOrder.message,
				focus: "eduStartPeriod_" + rowNum
			}
		}
		
		// 구분
		if (isBlankValue(division)) {
			return {
				valid: false,
				message: "구분이 선택되지 않았습니다.",
				focus: "eduDivision_" + rowNum
			};
		}
		
		if(division !== "졸업" && division !== "재학" && division !== "중퇴") {
			return {
				valid: false,
				message: "구분은 '졸업', '재학', '중퇴'만 선택할 수 있습니다.",
				focus: "eduDivision_" + rowNum
			};
		}
		
		// 학교명
		if (isBlankValue(schoolName)) {
			return {
				valid: false,
				message: "학교명이 입력되지 않았습니다.",
				focus: "eduSchoolName_" + rowNum
			};
		}
		
		var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
		if (jamoRegex.test(schoolName)) {
			return {
				valid: false,
				message: "학교명에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
				focus: "eduSchoolName_" + rowNum
			};
		}
		
		var schoolNameRegex = /^[가-힣a-zA-Z0-9_()&.,/ -]+$/;
		if(!schoolNameRegex.test(schoolName)) {
			return {
				valid: false,
				message: "학교명은 한글, 영문, 숫자, 특수문자(공백, '-', '_', '(', ')', '&', ',', '.', '/')로 입력해주세요.",
				focus: "eduSchoolName_" + rowNum
			};
		}
		
		var validSchoolLevel = schoolLevelCheck(schoolName, schoolLevel);
		if(!validSchoolLevel.valid) {
			return {
				valid: false,
				message: validSchoolLevel.message,
				focus: "eduSchoolName_" + rowNum
			};
		}
		
		
		// 소재지
		if (isBlankValue(location)) {
			return {
				valid: false,
				message: "학교 소재지를 선택해주세요",
				focus: "eduLocation_" + rowNum
			};
		}
		
		var validLocations = [
		  "서울", "경기", "인천", "부산", "대구", "광주", "대전",
		  "울산", "세종", "강원", "충북", "충남", "전북", "전남", "경북", "경남", "제주"
		];
		if (validLocations.indexOf(location) === -1) {
			return {
				valid: false,
				message: "학교 소재지 선택지 외의 입력이 들어왔습니다.",
				focus: "eduLocation_" + rowNum
			};
		}
		
		// 전공
		if (isBlankValue(major)) {
			return {
				valid: false,
				message: "전공을 입력해주세요",
				focus: "eduMajor_" + rowNum
			};
		}
		
		var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
		if (jamoRegex.test(major)) {
			return {
				valid: false,
				message: "이름에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
				focus: "eduMajor_" + rowNum
			};
		}
		
		var majorRegex = /^[가-힣a-zA-Z0-9 ·&\/\-()]+$/;
		if(!majorRegex.test(major)) {
			return {
				valid: false,
				message: "전공은 한글, 영문, 숫자 및 기본 기호(·, &, /, -, ())만 입력할 수 있습니다.",
				focus: "eduMajor_" + rowNum
			};
		}
		
		// 학점
		if (isBlankValue(grade)) {
			return {
				valid: false,
				message: "학점을 입력해주세요.(초중고의 경우 '해당없음' 또는 '-'을 입력해 주세요)",
				focus: "eduGrade_" + rowNum
			};
		}
		
		// 3.85, 3.85/4.5, 4.0, 1등급, A+, 해당없음, - 
		var gradeRegex = /^\d\.?\d?$/;
		if(!gradeRegex.test(grade)) {
			return {
				valid: false,
				message: "학점은 숫자와 '.'만을 이용해서 입력해주세요(ex: 3.8))('.'의 개수가 1개인지 확인해주세요)",
				focus: "eduGrade_" + rowNum
			};
		}
		
		var score = Number(grade);
		if (score> 4.5 || isNaN(score)) {
			return {
				valid: false,
				message: "학점은 4.5보다 클 수 없습니다.",
				focus: "eduGrade_" + rowNum
			};
		}
	}
	
	var overLapping = hasOverLappingPeriods(periods);
	if(overLapping.valid) {
		return {
			valid: false,
			message: "학력 기간이 서로 겹칩니다. 기간을 확인해주세요",
			focus: "eduEndPeriod_" + overLapping.focus
		};
	}
	
	return {
		valid: true,
		message: "",
		focus: ""
	};
}

function isBlankEducationRow(item) {
	if(!item || item.status !== "C") {
		return false;
	}
	
	return isBlankValue(item.startPeriod) && isBlankValue(item.endPeriod)
		&& isBlankValue(item.division) && isBlankValue(item.schoolName)
		&& isBlankValue(item.location) && isBlankValue(item.major)
		&& isBlankValue(item.grade);
}

function schoolLevelCheck(schoolName, schoolLevel) {
	
	var check = false;
	
	var lowerSchoolName = (schoolName || "").toLowerCase();
	
	schoolLevel.flat().forEach(function (level) {
		if (lowerSchoolName.indexOf(level) !== -1) {
			check = true;
		}
	});
	
	//대학원인 경우 석사과정인지 박서과정인지 입력
	if(lowerSchoolName.indexOf("대학원") !== -1 || lowerSchoolName.indexOf("graduate schooluate") !== -1) {
		
		var schoolNameRegex = /^(?:대학원\((석사|박사)\)|graduate school\((?:master|phd|ph\.d)\))$/
		if(!schoolNameRegex.test(lowerSchoolName)) {
			return {
				valid: false, 
				message: "대학원의 경우 '대학원(석사)'와 같이 과정도 입력해주세요"
			};
		}
	}
	
	
	if (!check) {
		return {
			valid: false,
			message: "학교급(초등학교, 중학교, 고등학교, 대학교 등)을 포함한 전체 학교명을 입력해 주세요.\n(입력 가능한 학교급은 입력칸에 마우스를 올리면 확인할 수 있습니다.)"
		};
	} else {
		return {
			valid: true,
			message : ""
		};
	}
	
}

/**
 * 경력 목록을 검증합니다.
 * 
 * @param {Array<Object>} careerList
 * @param {string} career.startPeriod
 * @param {string} career.endPeriod
 * @param {string} career.compName
 * @param {string} career.task
 * @param {string} career.location
 * @param {string} career.status CRUD 중 하나 해당 행의 작업을 표시
 * @returns {{ valid: boolean, message: string, focus: string }}
 */
function validationCareerList(recruitVo, careerList) {
	if (!Array.isArray(careerList)) {
		return {
			valid: false,
			message: "경력 목록 데이터가 올바르지 않습니다.",
			focus: ""
		};
	}

	// 경력 활성 항목 확인
	var activeCount = 0;
	for (var i = 0; i < careerList.length; i++) {
		var item = careerList[i];
		
		if (!item) {
			continue;
		}
		
		if(item.status === "D" || item.status == "X"){
			continue;
		}
		
		if (isBlankValue(item.startPeriod) && isBlankValue(item.endPeriod) && 
			isBlankValue(item.compName) && isBlankValue(item.task) && 
			isBlankValue(item.location)) {
			continue;
		}
			
		activeCount++;
	}

	// 경력이 0개면 확인할 이유 X
	if (activeCount === 0) {
		return {
			valid: true,
			message: "",
			focus: ""
		};
	}
	var birth = recruitVo.birth;
	var periods = [];

	for (var i = 0; i < careerList.length; i++) {
		var item = careerList[i];
		if (!item) { 
			continue; 
		}

		if (item.status === "D" || item.status === "X") {
			continue;
		}
		
		var rowNum = i + 1;
		
		var startPeriod = item.startPeriod	!= null ? String(item.startPeriod).trim() 	: "";
		var endPeriod 	= item.endPeriod 	!= null ? String(item.endPeriod).trim() 	: "";
		var compName 	= item.compName		!= null ? String(item.compName).trim() 		: "";
		var task 		= item.task			!= null ? String(item.task).trim() 			: "";
		var location 	= item.location		!= null ? String(item.location).trim() 		: "";
		
		// 전부 빈값이면 넘기기
		if(isBlankValue(startPeriod) && isBlankValue(endPeriod) && isBlankValue(compName) && isBlankValue(task) && isBlankValue(location)) {
			continue;
		}
		
		periods.push({
			start: toYearMonthNumber(startPeriod),
			end: toYearMonthNumber(endPeriod),
			rowNum: rowNum
		});
		
		// 입사일
		if(isBlankValue(startPeriod)) {
			return {
				valid: false,
				message: "입사일을 입력해주세요",
				focus: "carStartPeriod_" + rowNum		
			}
		}
		var validStartPeriod = isValidYearMonth(startPeriod, false);
		if(!validStartPeriod.valid) {
			return {
				valid: false,
				message: "입사일의 " + validStartPeriod.message,
				focus: "carStartPeriod_" + rowNum
			}
		}
		
		var validBirthStartPeriod = isValidPeriodOrder(birth, startPeriod);
		if(!validBirthStartPeriod.valid) {
			return {
				valid: false,
				message: "입사일이 생일보다 빠르거나 같을 수 없습니다.",
				focus: "carStartPeriod_" + rowNum
			}
		}
		

		// 퇴사일
		if(isBlankValue(endPeriod)) {
			return {
				valid: false,
				message: "퇴사일을 입력해주세요",
				focus: "carEndPeriod_" + rowNum
			};
		}
		var validEndPeriod = isValidYearMonth(endPeriod, false);
		if(!validEndPeriod.valid) {
			return {
				valid: false,
				message: "퇴사일의 " + validEndPeriod.message,
				focus: "carEndPeriod_" + rowNum
			};
		}

		// 입퇴사 역전 확인
		var validPeriodOrder = isValidPeriodOrder(startPeriod, endPeriod);
		if (!validPeriodOrder.valid) {
			return {
				valid: false,
				message: validPeriodOrder.message,
				focus: "carStartPeriod_" + rowNum
			}
		}
		
		// 회사명
		if(isBlankValue(compName)) {
			return {
				valid: false,
				message: "회사명을 입력해주세요.",
				focus: "carCompName_" + rowNum
			};
		}
		
		var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
		if (jamoRegex.test(compName)) {
			return {
				valid: false,
				message: "회사명에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
				focus: "carCompName_" + rowNum
			};
		}
		
		// 직무
		if(isBlankValue(task)) {
			return {
				valid: false,
				message: "부서/직급/직책을 입력해주세요.",
				focus: "carTask_" + rowNum
			};
		}
		var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
		if (jamoRegex.test(task)) {
			return {
				valid: false,
				message: "부서/직급/직책에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
				focus: "carTask" + rowNum
			};
		}
		
		var taskRegex = /^[가-힣a-zA-Z][가-힣a-zA-Z0-9 \/,()\-·&]+$/;
		if(!taskRegex.test(task)) {
			return {
				valid: false,
				message: "부서/직급/직책에 허용되지 않는 특수문자가 포함되어 있습니다.(한글, 영어, 숫자, 특수문자('/', '()', '-', '·', '&'))(시작은 한글 또는 영문으로 시작해야합니다.)",
				focus: "carTask_" + rowNum
			}
		}
		
		var taskCnt = task.split("/").length;
		if(taskCnt !== 3) {
			return {
				valid: false,
				message: "/를 이용해 부서, 직급, 직책을 구분해 3단계로 입력해주세요(ex: SW팀/사원/1년차)",
				focus: "carTask_" + rowNum
			}
		}
		
		// 근무 지역
		if(isBlankValue(location)) {
			return {
				valid: false,
				message: "근무 지역을 입력해주세요.",
				focus: "carLocation_" + rowNum
			};
		}
		
		var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
		if (jamoRegex.test(location)) {
			return {
				valid: false,
				message: "지역에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
				focus: "carLocation_" + rowNum
			};
		}
		
		var locationRegex = /^[가-힣a-zA-Z][가-힣a-zA-Z \-]+$/;
		if (!locationRegex.test(location)) {
			return {
				valid: false,
				message: "지역은 한글, 영문, 특수문자(' ', '-')만을 사용해 입력해주세요(시작은 한글 또는 영문으로 시작해야합니다.)",
				focus: "carLocation_" + rowNum
			};
		}
	}
	
	var overLapping = hasOverLappingPeriods(periods);
	if(overLapping.valid) {
		return {
			valid: false,
			message: "경력 기간이 서로 겹칩니다. 기간을 확인해주세요",
			focus: "carStartPeriod_" + overLapping.focus
		};
	}

	return {
		valid: true,
		message: "",
		focus: ""
	};
	
}

function validationCertificateList(recruitVo, certificateList) {
	if (!Array.isArray(certificateList)) {
		return {
			valid: false,
			message: "자격증 목록 데이터가 올바르지 않습니다.",
			focus: ""
		};
	}

	// 자격증 활성 항목 확인
	var activeCount = 0;
	for (var i = 0; i < certificateList.length; i++) {
		var item = certificateList[i];
		
		if (!item) {
			continue;
		}
		
		if(item.status === "D" || item.status === "X") {
			continue;
		}
		
		if(isBlankValue(item.qualifiName) && isBlankValue(item.acquDate) && isBlankValue(item.organizeName)) {
			continue;
		}
		
		activeCount++;
	}

	// 자격증이 0개면 확인할 이유 X
	if (activeCount === 0) {
		return {
			valid: true,
			message: "",
			focus: ""
		};
	}

	var birth = recruitVo.birth;
	
	for (var i = 0; i < certificateList.length; i++) {
		var item = certificateList[i];
		if(!item) {
			continue;
		}
		
		if(item.status === "D" || item.status === "X") {
			continue;
		}
		
		var rowNum = i + 1;
		
		var qualifiName		= item.qualifiName 	!= null ? String(item.qualifiName).trim() 	: "";
		var acquDate 		= item.acquDate		!= null ? String(item.acquDate).trim() 		: "";
		var organizeName 	= item.organizeName	!= null ? String(item.organizeName).trim() 	: "";
		
		
		// 전부 빈값은 그냥 넘기기
		if (isBlankValue(qualifiName) && isBlankValue(acquDate) && isBlankValue(organizeName)) {
			continue;
		}
				
		// 자격증명
		if(isBlankValue(qualifiName)) {
			return {
				valid: false,
				message: "자격증명을 입력해주세요.",
				focus: "certQualifiName_" + rowNum
			};
		}
		
		var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
		if (jamoRegex.test(qualifiName)) {
			return {
				valid: false,
				message: "자격증명에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
				focus: "certQualifiName_" + rowNum
			};
		}
		
		var qualifiRegex = /^[가-힣a-zA-Z0-9 \-\(\)\/\.·+#]+$/;
		if (!qualifiRegex.test(qualifiName)) {
			return {
				valid: false,
				message: "자격증명에 허용되지 않는 특수문자가 포함되어 있습니다.(한글, 영문, 숫자, 특수문자('-', '()', '/', '.', '·', '+', '#'))",
				focus: "certQualifiName_" + rowNum
			};
		}
		
		// 취득일
		if(isBlankValue(acquDate)) {
			return {
				valid: false,
				message: "발행일을 입력해주세요.",
				focus: "certAcquDate_" + rowNum
			};
		}
		
		var validAcquDate = isValidYearMonth(acquDate, false);
		if(!validAcquDate.valid) {
			return {
				valid: false,
				message: "자격증 취득일의 " + validAcquDate.message,
				focus: "certAcquDate_" + rowNum
			};
		}

		var validBirthAcquDate = isValidPeriodOrder(birth, acquDate)
		if(!validBirthAcquDate.valid) {
			return {
				valid: false,
				message: "자격증 취득일이 생일보다 빠르거나 같을 수 없습니다.",
				focus: "certAcquDate_" + rowNum
			};
		}
		
		// 발행처
		if(isBlankValue(organizeName)) {
			return {
				valid: false,
				message: "발행처를 입력해주세요.",
				focus: "certOrganizeName_" + rowNum
			};
		}
		var jamoRegex = /[\u3130-\u318Fㄱ-ㅎㅏ-ㅣ]/;
		if (jamoRegex.test(organizeName)) {
			return {
				valid: false,
				message: "발행처에 자음 또는 모음 단독 문자는 입력할 수 없습니다.",
				focus: "certOrganizeName_" + rowNum
			};
		}
		var organizeRegex = /^[가-힣a-zA-Z0-9 ()\.\-·&㈜]+$/;
		if (!organizeRegex.test(organizeName)) {
			return {
				valid: false,
				message: "발행처에 허용되지 않는 특수문자가 포함되어 있습니다. (한글, 영문, 숫자, 특수문자(' ', '()', '.', ',', '-', '·', '&'))",
				focus: "certOrganizeName_" + rowNum
			};
		}

	}
	
	return {
		valid: true,
		message: "",
		focus: ""
	};
}



// 빈 값 확인
function isBlankValue(v) {
	return v === undefined || v === null || String(v).trim() === "";
}


/**
 * 연월(YYYYMM 또는 YYYY.MM) 유효성 및 미래 연월 여부를 검증합니다.
 * @param {string} ymStr
 * @param {boolean} alowFuture
 * @returns {{ valid: boolean, message: string }}
 */
function isValidYearMonth(ymStr, allowFuture) {
	var parts = ymStr.split(".");
	
	if (parts.length === 1) {
		if (ymStr.length !== 6) {
			var year = ymStr.substring(0, 4);
			var month = ymStr.substring(4);

			return {
				valid: false,
				message: "년월 입력시 자릿수를 맞춰주세요. \n(년도: 4자리, 월: 2자리)\n- 년: " + year +"\n- 월: "+ month
			};
		}
	}
	else if (parts.length === 2) {
		if(parts[0].length !== 4) {
			return {
				valid: false,
				message: "년도는 4자리로 입력해주세요. (현재: " + parts[0] + ")"
			};
		}
		if(parts[1].length !== 2) {
			return {
				valid: false,
				message: "월은 2자리로 입력해주세요. (현재: " + parts[1] + ")"				
			};
		}
	} else {
		return {
			valid: false,
			message: "년월까지만 입력해주세요.(yyyyMM 또는 yyyymm)\n 현재 입력값: " + parts.join(" ")
		};
	}
	
	var digits = ymStr.replace(/\./g, "");
	if(!/^\d{6}$/.test(digits)) {
		return {
			valid: false,
			message: "년월은 숫자만 입력해주세요. (현재: " + ymStr + ")"
		};
	}
	
	var year = parseInt(digits.substring(0, 4), 10);
	var month = parseInt(digits.substring(4, 6), 10);
	
	var reasons = [];
	if (year < 1900 || year > 2999) {
		reasons.push("년도: 1900 ~ 2999년만 가능합니다. (현재: " + year + ")")
	}
	if (month < 1 || month > 12) {
		reasons.push("월: 01~12만 가능합니다. (현재: " + digits.substring(4, 6) + ")");
	}

	if(reasons.length > 0) {
		return {
			valid: false,
			message: "입력이 올바르지 않습니다.\n- " + reasons.join("\n- ") + "\n입력값: " + ymStr
		};
	}
	
	
	// 미래 허용
	var allowFutureFlag = Boolean(allowFuture);
	if (!allowFutureFlag) {
		var ymNum = toYearMonthNumber(ymStr);
		var now = new Date();
		var currentYmNum = now.getFullYear() * 100 + (now.getMonth() + 1);


		if (ymNum > currentYmNum) {
			return {
				valid: false,
				message: "미래 연월은 입력할 수 없습니다.\n(현재 연월: " + currentYmNum + ")"
			};
		}		
	}
	return { 
		valid: true, 
		message: "" 
	};
}

/**
 * YYYYMM 또는 YYYY.MM 문자열을 비교용 숫자(YYYYMM)로 변환합니다.
 * @param {string} ymStr
 * @returns {number}
 */
function toYearMonthNumber(ymStr) {
	
	var result = String(ymStr).replace(/\./g, "");
	
	if (result.length === 8) {
		result = result.slice(0, 6)	
	}
	
	return Number(result);
}

/**
 * 시작일과 종료일의 역전 여부를 확인합니다.
 * 
 */
function isValidPeriodOrder(startYm, endYm) {
	var startNum = toYearMonthNumber(startYm);
	var endNum = toYearMonthNumber(endYm);
	
	if (isNaN(startNum) || isNaN(endNum)) {
		return {
			valid: false,
			message: "기간 비교를 위한 연월 형식이 올바르지 않습니다."
		};
	}


	if(startNum >= endNum) {
		return {
			valid: false,
			message: "종료일은 시작일보다 빠르거나 같을 수 없습니다."
		}
	}
	
	return {
		valid: true, 
		message: ""
	}
}

/**
 * 학력 또는 경력 항목들의 기간이 겹치는지 확인합니다.
 */
function hasOverLappingPeriods(periods) {
	if(!Array.isArray(periods) || periods.length < 2) {
		return {
			valid: false, 
			focus: ""
		};
	}
	
	// 시작 연월 기준 오름 차순 복사 정렬
	var sorted = periods.slice().sort(function(a, b) {
		if (a.start != b.start) {
			return a.start - b.start;
		}
		return a.end - b.end;
	});
	
	for (var i = 0; i < sorted.length - 1; i++) {
		var current = sorted[i];
		var next = sorted[i+1];
		
		if(current.end > next.start) {
			return {
				valid: true, 
				focus: String(current.rowNum)
			};
		}
	}
	
	return {
		valid: false, 
		focus: ""
	};
}