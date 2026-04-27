package com.example.quiz_1150119.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz_1150119.request.AddInfoReq;
import com.example.quiz_1150119.respose.BasicRes;
import com.example.quiz_1150119.service.UserService;

@RestController
@CrossOrigin
@RequestMapping("/user")
public class UserControcller {
	
	@Autowired
	private UserService userService;
	
	@PostMapping(value="/register")
	public BasicRes addInfo(@RequestBody AddInfoReq req)//
	{
		return userService.addInfo(req.getEmail(), req.getName(), req.getPhone(), req.getAge());
	}
	
//	@GetMapping(value="/login")
//	public BasicRes login(@RequestParam("email") String email)
//	{
//		return userService.login(email);
//	}
	
	@PostMapping(value="/login")
	public BasicRes login(@RequestBody AddInfoReq req)
	{
		return userService.login(req.getEmail());
	}
}
