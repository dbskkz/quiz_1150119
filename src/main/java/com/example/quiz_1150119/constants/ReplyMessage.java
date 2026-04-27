package com.example.quiz_1150119.constants;

public enum ReplyMessage {

	SUCCESS(200, "Success"),//
	PARAM_EMAIL_ERROR(400, "Email error"),//
	PARAM_NAME_ERROR(400, "Name error"),//
	PARAM_AGE_ERROR(400, "Age error"),//
	EMAIL_NOT_FOUND(404,"Email not found"),//
	EMAIL_HAS_FOUND(409,"Email is found"),//
	START_DATE_IS_AFTER_END_DATE(400,"start date is after end date"),//
	START_DATE_IS_AFTER_TODAY_DATE(400,"start date is after today"),//
	TYPE_ERROE(400,"type error"),//
	OPTIONS_IS_EMPTY(400,"options is empty"),//
	OPTIONS_PARSER_ERROR(400,"options parser error"),//
	QUIZ_ID_ERROR(400,"Quiz id error"),//
	QUIZ_NOT_FOUND(400,"Quiz not found"),//
	ANSWER_IS_REQUIRED(400,"answer is required"),//
	ONLY_ONE_ANSWERS(400,"only one answers"),//
	OPTIONS_ANSWERS_MISMATCH(400,"options answers mismatch"),//
	ANSWERS_PARSER_ERROR(400,"answers parser error"),
	QUIZ_UPDATE_NOT_ALLOWED(400,"Quiz update not allowed");

	private int code;

	private String message;

	private ReplyMessage(int code, String message) {
		this.code = code;
		this.message = message;
	}

	public int getCode() {
		return code;
	}

	public String getMessage() {
		return message;
	}

}
