package com.example.quiz_1150119.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz_1150119.Entity.Fillin;
import com.example.quiz_1150119.Entity.FillinId;

@Repository
public interface FillinDao extends JpaRepository<Fillin, FillinId>{
	
	@Query(value="select * from fillin where quiz_id = ?1",nativeQuery = true)
	public List<Fillin> getByQuizId(int quizId);
}
