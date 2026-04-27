package com.example.quiz_1150119.respose;

public class BasicRes {
	
	//狀態碼:請求服務的結果代碼
	private int code;
	
	//請求服務的結果訊息
	private String msg;

	public BasicRes() {
		super();
		// TODO Auto-generated constructor stub
	}

	public BasicRes(int code, String msg) {
		super();
		this.code = code;
		this.msg = msg;
	}

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

}
