package com.example.quiz_1150119.respose;

import java.util.List;

import com.example.quiz_1150119.Entity.Quiz;

public class GetQuizListRes extends BasicRes {

	private List<Quiz> quizList;

	public GetQuizListRes() {
		super();
	}

	public GetQuizListRes(int code, String msg) {
		super(code, msg);
	}

	public GetQuizListRes(int code, String msg, List<Quiz> quizList) {
		super(code, msg);
		this.quizList = quizList;
	}

	public List<Quiz> getQuizList() {
		return quizList;
	}

	public void setQuizList(List<Quiz> quizList) {
		this.quizList = quizList;
	}

}
