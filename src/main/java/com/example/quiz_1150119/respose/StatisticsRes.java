package com.example.quiz_1150119.respose;

import java.util.List;

import com.example.quiz_1150119.vo.AnswersVo;

public class StatisticsRes extends BasicRes {

	private List<AnswersVo> answersVoList;

	public StatisticsRes() {
		super();
		// TODO Auto-generated constructor stub
	}

	public StatisticsRes(int code, String msg) {
		super(code, msg);
		// TODO Auto-generated constructor stub
	}

	public StatisticsRes(int code, String msg, List<AnswersVo> answersVoList) {
		super(code, msg);
		this.answersVoList = answersVoList;
	}

	public List<AnswersVo> getAnswersVoList() {
		return answersVoList;
	}

	public void setAnswersVoList(List<AnswersVo> answersVoList) {
		this.answersVoList = answersVoList;
	}
	
}
