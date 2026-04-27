package com.example.quiz_1150119.vo;

import java.time.LocalDate;
import java.util.List;

import com.example.quiz_1150119.Entity.User;

//一個feedbackVo表一個使用者對一張問卷的填答
public class FeedbackVo {

	private User user;

	private List<AnswersVo> answersVo;

	private LocalDate fillDate;

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public List<AnswersVo> getAnswersVo() {
		return answersVo;
	}

	public void setAnswersVo(List<AnswersVo> answersVo) {
		this.answersVo = answersVo;
	}

	public LocalDate getFillDate() {
		return fillDate;
	}

	public void setFillDate(LocalDate fillDate) {
		this.fillDate = fillDate;
	}

	public FeedbackVo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public FeedbackVo(User user, List<AnswersVo> answersVo, LocalDate fillDate) {
		super();
		this.user = user;
		this.answersVo = answersVo;
		this.fillDate = fillDate;
	}

}
