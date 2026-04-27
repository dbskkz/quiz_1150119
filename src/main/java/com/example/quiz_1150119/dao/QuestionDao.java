package com.example.quiz_1150119.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz_1150119.Entity.Question;
import com.example.quiz_1150119.Entity.QuestionId;

import jakarta.transaction.Transactional;

@Repository
public interface QuestionDao extends JpaRepository<Question, QuestionId>{
	
	@Modifying
	@Transactional
	@Query(value = "insert into question (quiz_id, question_id, question, type,"//
			+ " `required`, `options`) value (?1, ?2, ?3, ?4, ?5, ?6)", nativeQuery = true)
	public void inesert(int quizId,int questionId,String question,
			String type,boolean required,String options);
	
	@Query(value = "select * from question where quiz_id = ?1", nativeQuery = true)
	public List<Question> GetByQuizId(int quizId);
	
	@Modifying
	@Transactional
	@Query(value = "delete from question where quiz_id in (?1)", nativeQuery = true)
	public int delete(List<Integer> quizIds);
}
