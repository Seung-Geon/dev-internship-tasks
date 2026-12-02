package com.spring.board.vo;

import java.util.List;

public class RecruitMainVo {
	private RecruitVo recruitVo;
	private List<EducationVo> educationList;
	private List<CareerVo> careerList;
	private List<CertificateVo> certificateList;
	private String totalEducationPeriod;
	private String totalCareerPeriod;
	private String expectedSalary;
	
	public RecruitVo getRecruitVo() {
		return recruitVo;
	}
	public void setRecruitVo(RecruitVo recruitVo) {
		this.recruitVo = recruitVo;
	}
	public List<EducationVo> getEducationList() {
		return educationList;
	}
	public void setEducationList(List<EducationVo> educationList) {
		this.educationList = educationList;
	}
	public List<CareerVo> getCareerList() {
		return careerList;
	}
	public void setCareerList(List<CareerVo> careerList) {
		this.careerList = careerList;
	}
	public List<CertificateVo> getCertificateList() {
		return certificateList;
	}
	public void setCertificateList(List<CertificateVo> certificateList) {
		this.certificateList = certificateList;
	}
	
	public String getTotalEducationPeriod() {
		return totalEducationPeriod;
	}
	public void setTotalEducationPeriod(String totalEducationPeriod) {
		this.totalEducationPeriod = totalEducationPeriod;
	}
	public String getTotalCareerPeriod() {
		return totalCareerPeriod;
	}
	public void setTotalCareerPeriod(String totalCareerPeriod) {
		this.totalCareerPeriod = totalCareerPeriod;
	}
	public String getExpectedSalary() {
		return expectedSalary;
	}
	public void setExpectedSalary(String expectedSalary) {
		this.expectedSalary = expectedSalary;
	}
}
