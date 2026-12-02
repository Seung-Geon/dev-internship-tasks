package com.spring.board.dao.impl;

import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.board.dao.RecruitDao;
import com.spring.board.vo.CareerVo;
import com.spring.board.vo.CertificateVo;
import com.spring.board.vo.EducationVo;
import com.spring.board.vo.RecruitVo;

@Repository
public class RecruitDaoImpl implements RecruitDao {

	@Autowired
	private SqlSession sqlSession;

	@Override
	public RecruitVo selectRecruit(RecruitVo recruitVo) {
		// TODO Auto-generated method stub
		return sqlSession.selectOne("recruit.recruitOne", recruitVo);
	}

	@Override
	public List<EducationVo> selectEducationList(String seq) {
		// TODO Auto-generated method stub
		return sqlSession.selectList("recruit.educationList", seq);
	}

	@Override
	public List<CareerVo> selectCareerList(String seq) {
		// TODO Auto-generated method stub
		return sqlSession.selectList("recruit.careerList", seq);
	}

	@Override
	public List<CertificateVo> selectCertificateList(String seq) {
		// TODO Auto-generated method stub
		return sqlSession.selectList("recruit.certificateList", seq);
	}

	@Override
	public RecruitVo selectRecruitByPhone(String phone) {
		// TODO Auto-generated method stub
		return sqlSession.selectOne("recruit.selectOnebyPhone", phone);
	}

	@Override
	public int insertRecruit(RecruitVo recruitVo) {
		// TODO Auto-generated method stub
		return sqlSession.insert("recruit.insertRecruit", recruitVo);
	}

	@Override
	public int updateRecruit(RecruitVo recruitVo) {
		// TODO Auto-generated method stub
		return sqlSession.update("recruit.updateRecruit", recruitVo);
	}

	@Override
	public int deleteEducationList(List<EducationVo> educationDeleteList) {
		// TODO Auto-generated method stub
		return sqlSession.delete("recruit.deleteEduList", educationDeleteList);
	}

	@Override
	public int insertEducationList(List<EducationVo> educationInsertList) {
		// TODO Auto-generated method stub
		return sqlSession.insert("recruit.insertEduList", educationInsertList);
	}

	@Override
	public int updateEducationList(List<EducationVo> educationUpdateList) {
		// TODO Auto-generated method stub
		return sqlSession.update("recruit.updateEduList", educationUpdateList);
	}

	@Override
	public int deleteCareerList(List<CareerVo> careerDeleteList) {
		// TODO Auto-generated method stub
		return sqlSession.delete("recruit.deleteCarList", careerDeleteList);
	}

	@Override
	public int insertCareerList(List<CareerVo> careerInsertList) {
		// TODO Auto-generated method stub
		return sqlSession.insert("recruit.insertCarList", careerInsertList);
	}

	@Override
	public int updateCareerList(List<CareerVo> careerUpdateList) {
		// TODO Auto-generated method stub
		return sqlSession.update("recruit.updateCarList", careerUpdateList);
	}

	@Override
	public int deleteCertificateList(List<CertificateVo> certificateDeleteList) {
		// TODO Auto-generated method stub
		return sqlSession.delete("recruit.deleteCertList", certificateDeleteList);
	}

	@Override
	public int insertCertificateList(List<CertificateVo> certificateInsertList) {
		// TODO Auto-generated method stub
		return sqlSession.insert("recruit.insertCertList", certificateInsertList);
	}

	@Override
	public int updateCertificateList(List<CertificateVo> certificateUpdateList) {
		// TODO Auto-generated method stub
		return sqlSession.update("recruit.updateCertList", certificateUpdateList);
	}
	
	
}
