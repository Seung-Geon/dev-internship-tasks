package com.spring.board.dao;

import java.util.List;

import com.spring.board.vo.CareerVo;
import com.spring.board.vo.CertificateVo;
import com.spring.board.vo.EducationVo;
import com.spring.board.vo.RecruitVo;

public interface RecruitDao {

	RecruitVo selectRecruit(RecruitVo recruitVo);

	List<EducationVo> selectEducationList(String seq);

	List<CareerVo> selectCareerList(String seq);

	List<CertificateVo> selectCertificateList(String seq);

	RecruitVo selectRecruitByPhone(String phone);

	int insertRecruit(RecruitVo recruitVo);

	int updateRecruit(RecruitVo recruitVo);

	int deleteEducationList(List<EducationVo> educationDeleteList);

	int insertEducationList(List<EducationVo> educationInsertList);

	int updateEducationList(List<EducationVo> educationUpdateList);

	int deleteCareerList(List<CareerVo> careerDeleteList);

	int insertCareerList(List<CareerVo> careerInsertList);

	int updateCareerList(List<CareerVo> careerUpdateList);

	int deleteCertificateList(List<CertificateVo> certificateDeleteList);

	int insertCertificateList(List<CertificateVo> certificateInsertList);

	int updateCertificateList(List<CertificateVo> certificateUpdateList);
	
	
}
