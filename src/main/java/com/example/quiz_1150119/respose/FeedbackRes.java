package com.example.quiz_1150119.respose;

import java.util.List;

import com.example.quiz_1150119.vo.FeedbackVo;


public class FeedbackRes extends BasicRes {
	
	private int quizId;
	
	private List<FeedbackVo> feedbackVoList;

	public FeedbackRes() {
		super();
		// TODO Auto-generated constructor stub
	}

	public FeedbackRes(int code, String msg) {
		super(code, msg);
		// TODO Auto-generated constructor stub
	}

	public FeedbackRes(int code, String msg, int quizId, List<FeedbackVo> feedbackVoList) {
		super(code, msg);
		this.quizId = quizId;
		this.feedbackVoList = feedbackVoList;
	}

	public int getQuizId() {
		return quizId;
	}

	public void setQuizId(int quizId) {
		this.quizId = quizId;
	}

	public List<FeedbackVo> getFeedbackVoList() {
		return feedbackVoList;
	}

	public void setFeedbackVoList(List<FeedbackVo> feedbackVoList) {
		this.feedbackVoList = feedbackVoList;
	}

	
	

}
