package com.example.quiz_1150119.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz_1150119.request.FillinReq;
import com.example.quiz_1150119.respose.BasicRes;
import com.example.quiz_1150119.respose.FeedbackRes;
import com.example.quiz_1150119.respose.StatisticsRes;
import com.example.quiz_1150119.service.FillinService;

import jakarta.validation.Valid;

@CrossOrigin
@RestController
@RequestMapping("/quiz")
public class FillinController {
	
	@Autowired
	private FillinService fillinService;
	
	@PostMapping("/fillin")
	public BasicRes fill(@Valid @RequestBody FillinReq req)//
	{
		return fillinService.fill(req);
	}
	
	@GetMapping("/feedback")
	public FeedbackRes feedback(@RequestParam("quizId") int quizId) 
	{
		return fillinService.feedback(quizId);
	}
	
	@GetMapping("/statistics")
	public StatisticsRes statistics(@RequestParam("quizId") int quizId)
	{
		return fillinService.statistics(quizId);
	}

}
