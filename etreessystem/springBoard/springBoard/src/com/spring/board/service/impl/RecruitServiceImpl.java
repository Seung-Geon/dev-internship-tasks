package com.spring.board.service.impl;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.board.dao.RecruitDao;
import com.spring.board.service.RecruitService;
import com.spring.board.vo.CareerVo;
import com.spring.board.vo.CertificateVo;
import com.spring.board.vo.EducationVo;
import com.spring.board.vo.RecruitMainVo;
import com.spring.board.vo.RecruitVo;

@Service
public class RecruitServiceImpl implements RecruitService {

	private static final Pattern GRADE_RATIO_PATTERN = Pattern.compile("^(\\d+(?:\\.\\d+)?)\\s*(?:/\\s*(\\d+(?:\\.\\d+)?))?$");
	
	@Autowired
	RecruitDao recruitDao;

	@Override
	public RecruitMainVo selectMainPage(RecruitVo recruitVo) {
		
		RecruitMainVo recruit = new RecruitMainVo();
		
		if(recruitVo.getPhone().indexOf('-') == -1) {
			recruitVo.setPhone(changePhoneNumber(recruitVo.getPhone()));
		}
		
		RecruitVo recruitTempVo = recruitDao.selectRecruit(recruitVo);	// 있는지 체크
		if (recruitTempVo != null) {
			recruit.setRecruitVo(recruitTempVo);
			String seq = recruit.getRecruitVo().getSeq();
			
			// 이미 작성한 내용을 추가로 불러오기
			List<EducationVo> educationList = recruitDao.selectEducationList(seq);
			recruit.setEducationList(educationList);
			
			List<CareerVo> careerList = recruitDao.selectCareerList(seq);
			recruit.setCareerList(careerList);
			
			List<CertificateVo> certificateList = recruitDao.selectCertificateList(seq);
			recruit.setCertificateList(certificateList);
						
			recruit.setTotalEducationPeriod(findHighestEdu(educationList));
			
			
			StringBuilder totalCareerPeriod = new StringBuilder();
			
			int totalCareerYears = 0;
			int totalCareerMonths = 0;
			
			if(!careerList.isEmpty()) {
				
				List<int[]> periods = new ArrayList<>();
				
				for (CareerVo item : careerList) {
					

					int startYm = toYearMonthNumber(trimToEmpty(item.getStartPeriod()));
					int endYm = toYearMonthNumber(trimToEmpty(item.getEndPeriod()));;
					
					periods.add(new int[] {startYm, endYm});
				}

			    Collections.sort(periods, new Comparator<int[]>() {
			        @Override
			        public int compare(int[] a, int[] b) {
			            if (a[0] != b[0]) {
			                return a[0] - b[0];
			            }
			            return a[1] - b[1];
			        }
			    });

			    List<int[]> merged = new ArrayList<>();
			    
			    for(int[] period: periods) {
			    	if(merged.isEmpty()) {
			    		merged.add(new int[] {period[0], period[1]});
			    		continue;
			    	}
			    	
			    	int[] last = merged.get(merged.size() - 1);
			    	
			    	if(period[0] <= last[1]) {
			    		if(period[1] > last[1]) {
			    			last[1] = period[1];
			    		}
			    	} else {
			    		merged.add(new int[] {period[0], period[1]});
			    	}
			    }
			    
			    int totalMonths = 0;
			    
			    for(int[] period: merged) {
			    	totalMonths += toMonthIndex(period[1]) - toMonthIndex(period[0]) + 1;
			    }
			    
			   totalCareerYears = totalMonths / 12;
			   totalCareerMonths = totalMonths % 12;
			    
				totalCareerPeriod.append("경력 ").append(totalCareerYears)
									.append("년").append(" ").append(totalCareerMonths)
									.append("개월");
			} else {
				totalCareerPeriod.append("경력 없음");
			}
			recruit.setTotalCareerPeriod(totalCareerPeriod.toString());
			recruit.setExpectedSalary("회사내규에 따름");

		}
		else {
			recruitVo.setStatus("C");
			recruit.setRecruitVo(recruitVo);
		}
				
		return recruit;
	}

	@Override
	@Transactional
	public Map<String, Object> saveRecruit(RecruitMainVo recruit) {
		
		Map<String, Object> results = new HashMap<>();
		
		RecruitVo recruitVo = recruit.getRecruitVo();
		List<EducationVo> educationList = recruit.getEducationList();
		List<CareerVo> careerList = recruit.getCareerList();
		List<CertificateVo> certificateList = recruit.getCertificateList();

		
		if (!selectSamePhone(recruitVo.getName(), recruitVo.getPhone())) {
			results.put("success", "N");
			results.put("message", "이미 사용된 전화번호입니다.");
			
			return results;
		}
		
		RecruitVo recruitTempVo = recruitDao.selectRecruit(recruitVo);	// 있는지 확인

		// 이미 제출 상태이면 추가 제출 X
		if (recruitTempVo != null && "Y".equals(recruitTempVo.getSubmit())) {
			results.put("success", "N");
			results.put("message", "이미 제출된 지원서입니다.");
			
			return results;
		}
		
		// 1. 값 검증
		int validationCnt = validationRecruit(recruit, results);
		
		if (validationCnt != 0) {
			results.put("success", "N");
			results.put("message", "입력값 검증에 실패했습니다.");
			return results;
		}
		
		int queryResult;
		
		//신규 생성인 경우
		if("C".equals(recruitVo.getStatus())) {
			queryResult = recruitDao.insertRecruit(recruitVo);
			
			if (queryResult != 1) {
				results.put("success", "N");
				results.put("message", "입사 지원서 저장에 실패했습니다.");
				
				return results;
			}
			
		}
		
		// 업데이트가 있는 경우
		else if("U".equals(recruitVo.getStatus())) {
			queryResult = recruitDao.updateRecruit(recruitVo);
			
			if (queryResult != 1) {
				results.put("success", "N");
				results.put("message", "입사 지원서 업데이트에 실패했습니다.");
				
				return results;
			}
		}

		recruitTempVo = recruitDao.selectRecruit(recruitVo);// 다른 데이터 들에 Seq를 넣기 위함
		String seq;
		if (recruitTempVo != null) {
			String name = recruitTempVo.getName();
			String phone = recruitTempVo.getPhone();
			
			if(!name.equals(recruitVo.getName()) || !phone.equals(recruitVo.getPhone())) {
				results.put("success", "N");
				results.put("message", "저장되어 있는 지원서의 이름/연락처와 수정본의 이름/연락처가 서로 다릅니다.");
				
				return results;
			}
		}
		seq = recruitTempVo.getSeq();
		
		
		if (educationList != null && educationList.size() != 0) {
			
			// 현재 프로젝트의 환경에서 람다 지원X
			//educationList.forEach(education -> education.setSeq(seq));
			
			Map<String, List<EducationVo>> educationByStatus = new HashMap();
			
			for (EducationVo item: educationList) {
		
				String key = item.getStatus();
				
				if (!educationByStatus.containsKey(key)) {
					educationByStatus.put(key, new ArrayList<EducationVo>());
				}
				
				if ("C".equals(key)) {
					item.setSeq(seq);
				}
				
				educationByStatus.get(key).add(item);
			}
			
			// 삭제
			if (educationByStatus.containsKey("D")) {
				List<EducationVo> educationDeleteList = educationByStatus.get("D");
				
				// 리스트로 삭제
				queryResult = recruitDao.deleteEducationList(educationDeleteList);
				if (queryResult != educationDeleteList.size()) {
					throw new RuntimeException("학력 정보 삭제 중 에러가 발생했습니다.");
				}
				
			}
			
			// 생성
			if (educationByStatus.containsKey("C")) {
				List<EducationVo> educationInsertList = educationByStatus.get("C");;
				
				queryResult = recruitDao.insertEducationList(educationInsertList);
				if (queryResult != educationInsertList.size()) {
					throw new RuntimeException("학력 정보 삽입 중 에러가 발생했습니다.");
				}
			}
			
			// 업데이트
			if (educationByStatus.containsKey("U")) {
				List<EducationVo> educationUpdateList = educationByStatus.get("U");;
				queryResult = recruitDao.updateEducationList(educationUpdateList);
			}
		}

		// 경력
		if (careerList != null && careerList.size() != 0) {
			Map<String, List<CareerVo>> careerByStatus = new HashMap();
			
			for (CareerVo item: careerList) {
		
				String key = item.getStatus();
				
				if (!careerByStatus.containsKey(key)) {
					careerByStatus.put(key, new ArrayList<CareerVo>());
				}

				if ("C".equals(key)) {
					item.setSeq(seq);
				}
				
				careerByStatus.get(key).add(item);
			}
			
			// 삭제
			if (careerByStatus.containsKey("D")) {
				List<CareerVo> careerDeleteList = careerByStatus.get("D");
				
				// 리스트로 삭제
				queryResult = recruitDao.deleteCareerList(careerDeleteList);
				if (queryResult != careerDeleteList.size()) {
					throw new RuntimeException("경력 정보 삭제 중 에러가 발생했습니다.");
				}
				
			}
			
			// 생성
			if (careerByStatus.containsKey("C")) {
				List<CareerVo> careerInsertList = careerByStatus.get("C");
				
				queryResult = recruitDao.insertCareerList(careerInsertList);
				if (queryResult != careerInsertList.size()) {
					throw new RuntimeException("경력 정보 삽입 중 에러가 발생했습니다.");
				}
			}
			
			// 업데이트
			if (careerByStatus.containsKey("U")) {
				List<CareerVo> careerUpdateList = careerByStatus.get("U");
				queryResult = recruitDao.updateCareerList(careerUpdateList);

			}
		}
		
		// 자격증
		if (certificateList != null && certificateList.size() != 0) {
			Map<String, List<CertificateVo>> certificateByStatus = new HashMap();
			
			for (CertificateVo item: certificateList) {
		
				String key = item.getStatus();
				
				if (!certificateByStatus.containsKey(key)) {
					certificateByStatus.put(key, new ArrayList<CertificateVo>());
				}
				
				if ("C".equals(key)) {
					item.setSeq(seq);
				}
				
				certificateByStatus.get(key).add(item);
			}
			
			// 삭제
			if (certificateByStatus.containsKey("D")) {
				List<CertificateVo> certificateDeleteList = certificateByStatus.get("D");
				
				// 리스트로 삭제
				queryResult = recruitDao.deleteCertificateList(certificateDeleteList);
				if (queryResult != certificateDeleteList.size()) {
					throw new RuntimeException("자격증 정보 삭제 중 에러가 발생했습니다.");
				}
				
			}
			
			// 생성
			if (certificateByStatus.containsKey("C")) {
				List<CertificateVo> certificateInsertList = certificateByStatus.get("C");
				
				queryResult = recruitDao.insertCertificateList(certificateInsertList);
				if (queryResult != certificateInsertList.size()) {
					throw new RuntimeException("자격증 정보 삽입 중 에러가 발생했습니다.");
				}
			}
			
			// 업데이트
			if (certificateByStatus.containsKey("U")) {
				List<CertificateVo> certificateUpdateList = certificateByStatus.get("U");
				queryResult = recruitDao.updateCertificateList(certificateUpdateList);
			}
		}
		
		results.put("success", "Y");
		return results;
	}

	@Override
	public boolean selectSamePhone(String name, String phone) {
		
		if(phone.indexOf('-') == -1) {
			phone = changePhoneNumber(phone);
		}
		RecruitVo recruitVo = recruitDao.selectRecruitByPhone(phone);
		
		if(recruitVo == null) {
			return true;
		}
		
		if(recruitVo != null && Objects.equals(name, recruitVo.getName())) {
			return true;
		} 
		return false;
	}
	
	
	
// -------------------------------------------------------------------------------------------	
	/**
	 * 학교명(학교급)과 전공을 기반으로 제도상 이수 연한(년제)을 추정합니다.
	 * 표기용 휴리스틱이며, 판별이 어려운 경우 빈 문자열을 반환합니다.
	 */
	private String findHighestEdu(List<EducationVo> eduList) {
		if (eduList == null || eduList.isEmpty()) {
			return "학력 없음";
		}
		
		int maxScore = 0;
		String highestEdu = "학력 없음";
		
		StringBuilder sb = new StringBuilder();
		
		for (EducationVo edu: eduList) {
			if (edu == null || !"졸업".equals(edu.getDivision())) {
				continue;
			}
			
			String name = edu.getSchoolName();
			if(name == null || name.trim().isEmpty()) {
				continue;
			}
			
			String lowerName = name.toLowerCase().trim();
			int currentScore = 0;
			String currentEdu = "";
			
			String endPeriod = edu.getEndPeriod().replace(".", "");
			String startPeriod = edu.getStartPeriod().replace(".", "");
			
			int months = (Integer.parseInt(endPeriod.substring(0,4)) - Integer.parseInt(startPeriod.substring(0,4))) * 12;
			months += (Integer.parseInt(endPeriod.substring(4)) - Integer.parseInt(startPeriod.substring(4))) + 1; 
			
			if (lowerName.contains("대학원") 	|| lowerName.contains("석사") || 
				lowerName.contains("박사") 	|| lowerName.contains("graduate school") || 
				lowerName.contains("master") || lowerName.contains("phd") || 
				lowerName.contains("ph.d")) {
				
				currentScore = 6;	
				if(lowerName.contains("석사") || lowerName.contains("master")) {
					currentEdu = "대학원(석사)";
				} 
				else if(lowerName.contains("박사") || lowerName.contains("phd") || lowerName.contains("ph.d")) {
					currentEdu = "대학원(박사)";
				}
			}
			
			// 전문대학
	        else if (lowerName.contains("전문대학") || lowerName.contains("junior college") || 
	        		 lowerName.contains("community college") || lowerName.contains("associate")) {
	            currentScore = 4;
	            currentEdu = "전문대학(2·3년)";
	        }
			
			// 대학
	        else if (lowerName.contains("대학교") || lowerName.contains("대학") || 
	        		 lowerName.contains("방통대") || lowerName.contains("학점은행") || 
	        		 lowerName.contains("독학사") || lowerName.contains("university") || 
	        		 lowerName.contains("college") || lowerName.contains("bachelor")) {
	        	
	            currentScore = 5;
	            currentEdu = "대학교(4년)";
	        }
			// 고등학교
			else if (lowerName.contains("고등학교") || lowerName.endsWith("고") || 
					 lowerName.endsWith("고교") || lowerName.contains("검정고시") || 
					 lowerName.contains("high school") || lowerName.contains("ged")) {
				
				currentScore = 3;
				currentEdu = "고등학교";
			}
			
			// 중학교
	        else if (lowerName.contains("중학교") || lowerName.endsWith("중") || lowerName.contains("middle school")) {
	            currentScore = 2;
	            currentEdu = "중학교";
	        }
	        // 초등학교
	        else if (lowerName.contains("초등학교") || lowerName.endsWith("초") || lowerName.contains("elementary school")) {
	            currentScore = 1;
	            currentEdu = "초등학교";
	        }
			
			if (currentScore > maxScore) {
				maxScore = currentScore;
				highestEdu = currentEdu;
			}
		}
		
		
		if ("학력 없음".equals(highestEdu)) {
			return highestEdu;
		} else {
			return sb.append(highestEdu).append(" 졸업").toString();
		}
	}

	private boolean isBlank(String value) {
		return value == null || "".equals(value.trim());
	}

	private int toMonthIndex(int yyyyMM) {
		return (yyyyMM / 100) * 12 + (yyyyMM % 100);
	}
	
	private String changePhoneNumber(String phone) {
		
		StringBuilder sb = new StringBuilder();
		
		sb.append(phone.replace("-", ""));
		sb.insert(3, "-");
		sb.insert(8, "-");
		
		return sb.toString();
	}
	
	private String trimToEmpty(String value) {
		return value == null ? "" : value.trim();
	}

	private boolean isSkippedStatus(String status) {
		return "D".equals(status) || "X".equals(status);
	}

	private boolean isValidBirth(String birth) {
		if (!birth.matches("^(19|20)\\d{2}\\.?(0[1-9]|1[0-2])\\.?(0[1-9]|[12]\\d|3[01])$")) {
			return false;
		}

		String digits = birth.replace(".", "");
		int year = Integer.parseInt(digits.substring(0, 4));
		int month = Integer.parseInt(digits.substring(4, 6));
		int day = Integer.parseInt(digits.substring(6, 8));

		Calendar date = Calendar.getInstance();
		date.setLenient(false);
		date.clear();
		date.set(year, month - 1, day);
		try {
			date.getTime();
		} catch (IllegalArgumentException e) {
			return false;
		}

		Calendar now = Calendar.getInstance();
		Calendar today = Calendar.getInstance();
		today.clear();
		today.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));

		return !date.after(today);
	}

	private boolean isValidYearMonth(String yearMonth, boolean allowFuture) {
		if (!yearMonth.matches("^(19|20)\\d{2}\\.?(0[1-9]|1[0-2])$")) {
			return false;
		}
		if (allowFuture) {
			return true;
		}

		Calendar now = Calendar.getInstance();
		int currentYearMonth = now.get(Calendar.YEAR) * 100 + now.get(Calendar.MONTH) + 1;

		return toYearMonthNumber(yearMonth) <= currentYearMonth;
	}

	private int toYearMonthNumber(String yearMonth) {
		return Integer.parseInt(yearMonth.replace(".", ""));
	}

	private boolean hasOverlappingPeriods(List<int[]> periods) {
		for (int i = 0; i < periods.size(); i++) {
			int[] current = periods.get(i);
			for (int j = i + 1; j < periods.size(); j++) {
				int[] next = periods.get(j);
				if (current[1] > next[0] && next[1] > current[0]) {
					return true;
				}
			}
		}
		return false;
	}

	private boolean isValidGrade(String grade) {
		if (!grade.matches("^[가-힣a-zA-Z0-9 ./\\-+]+$")) {
			return false;
		}

		Matcher matcher = GRADE_RATIO_PATTERN.matcher(grade);
		if (!matcher.matches()) {
			return true;
		}

		double score = Double.parseDouble(matcher.group(1));
		if (score < 0) {
			return false;
		}

		String maxGrade = matcher.group(2);
		if (maxGrade != null) {
			double maxScore = Double.parseDouble(maxGrade);
			return maxScore > 0 && score <= maxScore;
		}

		return score <= 4.5;
	}

	private int validationRecruit(RecruitMainVo recruit, Map<String, Object> results) {
		
		List<String> errorRecruitVo = validationRecruitVo(recruit.getRecruitVo());
		List<String> errorEducationList = validationEducationList(recruit.getEducationList());
		List<String> errorCareerList = validationCareerList(recruit.getCareerList());
		List<String> errorCertificateList = validationCertificateList(recruit.getCertificateList());
		
		
		int count = 0;
		
		if (errorRecruitVo == null || errorRecruitVo.size() != 0) {
			results.put("errorRecruitVo", errorRecruitVo);
			count++;
		}
		
		if (errorEducationList == null || errorEducationList.size() != 0) {
			results.put("errorEducationList", errorEducationList);
			count++;
		}
		
		if (errorCareerList == null || errorCareerList.size() != 0) {
			results.put("errorCareerList", errorCareerList);
			count++;
		}
		
		if (errorCertificateList == null || errorCertificateList.size() != 0) {
			results.put("errorCertificateList", errorCertificateList);
			count++;
		}
		
		return count;
	}

	private List<String> validationRecruitVo(RecruitVo recruitVo) {
		
		List<String> results = new ArrayList<>();
		
		if(recruitVo == null) {
			results.add("지원서에 인적사항이 존재하지 않습니다.");
			
		} else {
			//name --------------------------------
			String name = trimToEmpty(recruitVo.getName());
			System.out.println("이름 입력값: " + name);
			if (isBlank(name)) {
				System.out.println("이름이 입력되지 않았습니다.");
				results.add("이름이 입력되지 않았습니다.");
			}
			else if(!name.matches("^[가-힣a-zA-Z ]+$")) {
				System.out.println("이름은 한글 또는 영문만 입력가능합니다.(공백 가능)");
				results.add("이름은 한글 또는 영문만 입력가능합니다.(공백 가능)");
			}
			
			//birth --------------------------------
			String birth = trimToEmpty(recruitVo.getBirth());
			System.out.println("생일 입력값: " + birth);
			if(isBlank(birth)) {
				System.out.println("생일이 입력되지 않았습니다.");
				results.add("생일이 입력되지 않았습니다.");
			}
			else if(!isValidBirth(birth)) {
				System.out.println("생일 입력값이 올바르지 않습니다.");
				results.add("생일의 입력 양식은 \'yyyyMMdd\' 또는 \'yyyy.MM.dd\' 입니다.");
			}
			
			//gender --------------------------------
			String gender = trimToEmpty(recruitVo.getGender());
			System.out.println("성별 입력값: " + gender);
			if(isBlank(gender)) {
				System.out.println("성별이 입력되지 않았습니다.");
				results.add("성별이 입력되지 않았습니다.");
			}
			else if(!"남성".equals(gender) && !"여성".equals(gender)) {
				System.out.println("성별의 입력은 \'남성\' 또는 \'여성\'만 가능합니다.");
				results.add("성별의 입력은 \'남성\' 또는 \'여성\'만 가능합니다.");
			}
			
			// phone --------------------------------
			String phone = trimToEmpty(recruitVo.getPhone());
			System.out.println("연락처 입력값: " + phone);
			if(isBlank(phone)) {
				System.out.println("연락처가 입력되지 않았습니다.");
				results.add("연락처가 입력되지 않았습니다.");
			}
			else if(!phone.matches("^\\d{3}-?\\d{4}-?\\d{4}$")) {
				System.out.println("연락처의 양식이 지켜지지 않았습니다.");
				results.add("연락처의 입력 양식은 \'01012345678\' 또는 \'010-1234-5678\'로 입력해야 합니다. ");
			}
			
			//email --------------------------------
			String email = trimToEmpty(recruitVo.getEmail());
			System.out.println("이메일 입력값: " + email);
			if(isBlank(email)) {
				System.out.println("이메일이 입력되지 않았습니다.");
				results.add("이메일이 입력되지 않았습니다.");
			}
			else if(!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
				System.out.println("이메일 입력 양식이 잘못되었습니다.");
				results.add("이메일은 test@test.com 와 같은 형식으로 작성해주세요.");
			}
			
			// addr --------------------------------
			String addr = trimToEmpty(recruitVo.getAddr());
			System.out.println("주소 입력값: " + addr);
			if(isBlank(addr)) {
				System.out.println("주소가 입력되지 않았습니다.");
				results.add("주소가 입력되지 않았습니다.");
			}
			else if(!addr.matches("^[가-힣a-zA-Z0-9-,(). ]+$")) {
				System.out.println("주소 입력 양식이 잘못되었습니다.");
				results.add("주소 입력시 한글, 영어, 숫자, 공백, -, ()로만 입력해주세요");
			}
			
			// location --------------------------------
			String location = trimToEmpty(recruitVo.getLocation());
			System.out.println("희망 근무지 입력값: " + location);
			if(isBlank(location)) {
				System.out.println("희망 근무지가 입력되지 않았습니다.");
				results.add("희망 근무지가 입력되지 않았습니다.");
			}
			else if(!location.matches("^(전국|서울|경기|인천|부산|대구|광주|대전|울산|세종|강원|충북|충남|전북|전남|경북|경남|제주)$")) {
				System.out.println("희망근무지가 선택지 외의 입력값이 들어왔습니다.");
				results.add("희망근무지 선택지외의 입력이 들어왔습니다.");
			}
			
			// workType --------------------------------
			String workType = trimToEmpty(recruitVo.getWorkType());
			System.out.println("근무형태 입력값: " + workType);
			if(isBlank(workType)) {
				System.out.println("근무형태가 입력되지 않았습니다.");
				results.add("근무형태가 입력되지 않았습니다.");
			}
			else if(!"정규직".equals(workType) && !"계약직".equals(workType)) {
				System.out.println("근무 형태는 \'계약직\' 또는 \'정규직\'만 가능합니다.");
				results.add("근무 형태는 \'계약직\' 또는 \'정규직\'만 가능합니다.");
			}
			// submit --------------------------------
			String submit = trimToEmpty(recruitVo.getSubmit());
			System.out.println("제출 입력값: " + submit);
			// 입력체크
			if(isBlank(submit)) {
				System.out.println("제출이 입력되지 않았습니다.");
				results.add("제출이 입력되지 않았습니다.");
			}
			// 양식 체크
			else if(!"Y".equals(submit) && !"N".equals(submit)) {
				System.out.println("제출에는 \'Y\'또는 \'N\'만 들어올 수 있습니다.");
				results.add("제출에는 \'Y\'또는 \'N\'만 들어올 수 있습니다.");
			}
		}
		
		return results;
	}
	
	private List<String> validationEducationList(List<EducationVo> list) {

		List<String> results = new ArrayList<String>();

		if (list == null) {
			results.add("학력 정보가 존재하지 않습니다.");
			return results;
		}

		List<int[]> periods = new ArrayList<int[]>();

		for (EducationVo item : list) {
			if (item == null || isSkippedStatus(item.getStatus())) {
				continue;
			}

			String schoolName = trimToEmpty(item.getSchoolName());
			String division = trimToEmpty(item.getDivision());
			String startPeriod = trimToEmpty(item.getStartPeriod());
			String endPeriod = trimToEmpty(item.getEndPeriod());
			String major = trimToEmpty(item.getMajor());
			String grade = trimToEmpty(item.getGrade());
			String location = trimToEmpty(item.getLocation());

			// 학교명 --------------------------------
			System.out.println("학교명 입력값: " + schoolName);
			if (isBlank(schoolName)) {
				results.add("학교명이 입력되지 않았습니다.");
			}

			// 구분 --------------------------------
			System.out.println("구분 입력값: " + division);
			if (isBlank(division)) {
				results.add("구분이 선택되지 않았습니다.");
			}
			else if (!division.matches("^(졸업|재학|중퇴)$")) {
				results.add("구분 선택지외의 입력이 들어왔습니다.");
			}

			// 입학일 --------------------------------
			System.out.println("입학일 입력값: " + startPeriod);
			if (isBlank(startPeriod)) {
				results.add("입학일이 입력되지 않았습니다.");
			}
			else if (!isValidYearMonth(startPeriod, false)) {
				results.add("입학일의 입력 양식은 'yyyyMM' 또는 'yyyy.MM' 입니다.");
			}

			// 졸업일 --------------------------------
			System.out.println("졸업일 입력값: " + endPeriod);
			if (isBlank(endPeriod)) {
				results.add("졸업(또는 졸업예정/중퇴)일이 입력되지 않았습니다.");
			}
			else if (!isValidYearMonth(endPeriod, true)) {
				results.add("졸업(또는 졸업예정/중퇴)일의 입력 양식은 'yyyyMM' 또는 'yyyy.MM' 입니다.");
			}

			if (!isBlank(startPeriod) && !isBlank(endPeriod)
					&& isValidYearMonth(startPeriod, false) && isValidYearMonth(endPeriod, true)) {
				int startYm = toYearMonthNumber(startPeriod);
				int endYm = toYearMonthNumber(endPeriod);
				if (startYm >= endYm) {
					results.add("졸업(또는 졸업예정/중퇴)일은 입학일보다 빠르거나 같을 수 없습니다.");
				} else {
					periods.add(new int[] { startYm, endYm });
				}
			}

			// 소재지 --------------------------------
			System.out.println("소재지 입력값: " + location);
			if (isBlank(location)) {
				results.add("소재지가 선택되지 않았습니다.");
			}
			else if (!location.matches("^(서울|경기|인천|부산|대구|광주|대전|울산|세종|강원|충북|충남|전북|전남|경북|경남|제주)$")) {
				results.add("학교 소재지 선택지 외의 입력이 들어왔습니다.");
			}

			// 전공 --------------------------------
			System.out.println("전공 입력값: " + major);
			if (isBlank(major)) {
				results.add("전공이 입력되지 않았습니다.");
			}
			else if (!major.matches("^[가-힣a-zA-Z0-9 ·&/\\-()]+$")) {
				results.add("전공은 한글, 영문, 숫자 및 기본 기호(·, &, /, -, ())만 입력할 수 있습니다.");
			}

			// 학점 --------------------------------
			System.out.println("학점 입력값: " + grade);
			if (isBlank(grade)) {
				results.add("학점이 입력되지 않았습니다.");
			}
			else if (!isValidGrade(grade)) {
				results.add("학점 입력값을 확인해주세요.");
			}
		}

		if (hasOverlappingPeriods(periods)) {
			results.add("학력 기간이 서로 겹칩니다. 기간을 확인해주세요");
		}

		return results;
	}

	private List<String> validationCareerList(List<CareerVo> careerList) {

		List<String> results = new ArrayList<String>();

		if (careerList == null) {
			return results;
		}

		int activeCount = 0;
		for (CareerVo item : careerList) {
			if (item != null && !isSkippedStatus(item.getStatus())) {
				activeCount++;
			}
		}
		if (activeCount == 0) {
			return results;
		}

		List<int[]> periods = new ArrayList<int[]>();

		for (CareerVo item : careerList) {
			if (item == null || isSkippedStatus(item.getStatus())) {
				continue;
			}

			String compName = trimToEmpty(item.getCompName());
			String location = trimToEmpty(item.getLocation());
			String startPeriod = trimToEmpty(item.getStartPeriod());
			String endPeriod = trimToEmpty(item.getEndPeriod());
			String task = trimToEmpty(item.getTask());

			// JSP에서 추가한 빈 행은 값 검증 대상에서 제외한다.
			boolean isEmptyRow = isBlank(compName) && isBlank(location) && isBlank(startPeriod)
					&& isBlank(endPeriod) && isBlank(task);
			if (isEmptyRow) {
				continue;
			}

			// 입사일 --------------------------------
			System.out.println("입사일 입력값: " + startPeriod);
			if (isBlank(startPeriod)) {
				results.add("입사일이 입력되지 않았습니다.");
			}
			else if (!isValidYearMonth(startPeriod, false)) {
				results.add("입사일의 입력 양식은 yyyyMM 또는 yyyy.MM 입니다.");
			}

			// 퇴사일 --------------------------------
			System.out.println("퇴사일 입력값: " + endPeriod);
			if (isBlank(endPeriod)) {
				results.add("퇴사일이 입력되지 않았습니다.");
			}
			else if (!isValidYearMonth(endPeriod, true)) {
				results.add("퇴사일의 입력 양식은 yyyyMM 또는 yyyy.MM 입니다.");
			}

			if (!isBlank(startPeriod) && !isBlank(endPeriod)
					&& isValidYearMonth(startPeriod, false) && isValidYearMonth(endPeriod, true)) {
				int startYm = toYearMonthNumber(startPeriod);
				int endYm = toYearMonthNumber(endPeriod);
				if (startYm >= endYm) {
					results.add("퇴사일은 입사일보다 빠르거나 같을 수 없습니다.");
				} else {
					periods.add(new int[] { startYm, endYm });
				}
			}

			// 회사명 --------------------------------
			System.out.println("회사명 입력값: " + compName);
			if (isBlank(compName)) {
				results.add("회사명이 입력되지 않았습니다.");
			}

			// 직무 --------------------------------
			System.out.println("직무 입력값: " + task);
			if (isBlank(task)) {
				results.add("직무가 입력되지 않았습니다.");
			}
			else if (!task.matches("^[가-힣a-zA-Z0-9 /,()\\-·&]+$")) {
				results.add("부서/직급/직책에 허용되지 않는 특수문자가 포함되어 있습니다.");
			}

			// 근무지 --------------------------------
			System.out.println("근무지 입력값: " + location);
			if (isBlank(location)) {
				results.add("근무지가 입력되지 않았습니다.");
			}
			else if (!location.matches("^[가-힣a-zA-Z \\-]+$")) {
				results.add("지역은 한글, 영문, 특수문자(' ', '-')만을 사용해 입력해주세요");
			}
		}

		if (hasOverlappingPeriods(periods)) {
			results.add("경력 기간이 서로 겹칩니다. 기간을 확인해주세요");
		}

		return results;
	}
	
	private List<String> validationCertificateList(List<CertificateVo> certificateList) {

		List<String> results = new ArrayList<String>();

		if (certificateList == null) {
			return results;
		}

		int activeCount = 0;
		for (CertificateVo item : certificateList) {
			if (item != null && !isSkippedStatus(item.getStatus())) {
				activeCount++;
			}
		}
		if (activeCount == 0) {
			return results;
		}

		for (CertificateVo item : certificateList) {
			if (item == null || isSkippedStatus(item.getStatus())) {
				continue;
			}

			String qualifiName = trimToEmpty(item.getQualifiName());
			String acquDate = trimToEmpty(item.getAcquDate());
			String organizeName = trimToEmpty(item.getOrganizeName());

			// JSP에서 추가한 빈 행은 값 검증 대상에서 제외한다.
			boolean isEmptyRow = isBlank(qualifiName) && isBlank(acquDate) && isBlank(organizeName);
			if (isEmptyRow) {
				continue;
			}

			// 자격증명 --------------------------------
			System.out.println("자격증명 입력값: " + qualifiName);
			if (isBlank(qualifiName)) {
				results.add("자격증명이 입력되지 않았습니다.");
			}
			else if (!qualifiName.matches("^[가-힣a-zA-Z0-9 \\-()/.·+#]+$")) {
				results.add("자격증명에 허용되지 않는 특수문자가 포함되어 있습니다.");
			}

			// 취득일 --------------------------------
			System.out.println("취득일 입력값: " + acquDate);
			if (isBlank(acquDate)) {
				results.add("취득일이 입력되지 않았습니다.");
			}
			else if (!isValidYearMonth(acquDate, false)) {
				results.add("취득일의 입력 양식은 yyyyMM 또는 yyyy.MM 입니다.");
			}

			// 발급기관명 --------------------------------
			System.out.println("발급기관명 입력값: " + organizeName);
			if (isBlank(organizeName)) {
				results.add("발급기관명이 입력되지 않았습니다.");
			}
			else if (!organizeName.matches("^[가-힣a-zA-Z0-9 ()\\.\\-·&㈜]+$")) {
				results.add("발행처에 허용되지 않는 특수문자가 포함되어 있습니다.");
			}
		}

		return results;
	}
}
