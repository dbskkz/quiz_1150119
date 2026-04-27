package com.example.quiz_1150119.respose;

import java.util.List;

import com.example.quiz_1150119.vo.QuestionVo;

public class GetQuestionListRes extends BasicRes {

	private List<QuestionVo> questionVoList;

	public GetQuestionListRes() {
		super();
	}

	public GetQuestionListRes(int code, String msg) {
		super(code, msg);
	}

	public GetQuestionListRes(int code, String msg, List<QuestionVo> questionVoList) {
		super(code, msg);
		this.questionVoList = questionVoList;
	}

	public List<QuestionVo> getQuestionVoList() {
		return questionVoList;
	}

	public void setQuestionVoList(List<QuestionVo> questionVoList) {
		this.questionVoList = questionVoList;
	}

}
