package com.example.quiz_1150119.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.quiz_1150119.Entity.Quiz;

import jakarta.transaction.Transactional;

@Repository
public interface QuizDao extends JpaRepository<Quiz, Integer> {

	@Modifying
	@Transactional // 同一次的操作1.有多個Dao 2.只有一個Dao但有多筆資料
	@Query(value = "insert into quiz(title, description, start_date, end_date, published) "//
			+ " value(?1, ?2, ?3, ?4, ?5)", nativeQuery = true)
	public void insert(String title, String description, LocalDate startDate, //
			LocalDate endDate, boolean published);

	@Query(value = "select max(id) from quiz", nativeQuery = true)
	public int getMaxId();

	@Modifying
	@Transactional
	@Query(value = "update quiz set title = ?2, description = ?3, "
			+ " start_date = ?4, end_date = ?5, published = ?6 where id = ?1", nativeQuery = true)
	public int update(int id, String title, String description, LocalDate startDate, //
			LocalDate endDate, boolean published);

	@Query(value = "select * from quiz", nativeQuery = true)
	public List<Quiz> getAll();

	@Query(value = "select * from quiz where Published = 1", nativeQuery = true)
	public List<Quiz> getAllPublished();

	@Modifying
	@Transactional
	@Query(value = "delete from quiz where id in (?)", nativeQuery = true)
	public void delete(List<Integer> quizIds);

	@Query(value = "select * from quiz where ?1", nativeQuery = true)
	public Quiz getById(int id);

	@Query(value = "select * from quiz where id = ?1 and start_date <= ?2 and ?2 <= end_date "
			+ " and published = 1", nativeQuery = true)
	public Quiz getPublishedQuizBetween(int id, LocalDate today);
	
	@Query(value = "select * from quiz where id = ?1 and start_date <= ?2 and "
			+ " published = 1", nativeQuery = true)
	public Quiz getPublishedQuizafter(int id, LocalDate date);
}
