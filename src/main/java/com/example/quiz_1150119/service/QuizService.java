package com.example.quiz_1150119.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.example.quiz_1150119.Entity.Question;
import com.example.quiz_1150119.Entity.Quiz;
import com.example.quiz_1150119.constants.ReplyMessage;
import com.example.quiz_1150119.constants.Type;
import com.example.quiz_1150119.dao.QuestionDao;
import com.example.quiz_1150119.dao.QuizDao;
import com.example.quiz_1150119.request.CreateQuizReq;
import com.example.quiz_1150119.request.UpdateQuizReq;
import com.example.quiz_1150119.respose.BasicRes;
import com.example.quiz_1150119.respose.GetQuestionListRes;
import com.example.quiz_1150119.respose.GetQuizListRes;
import com.example.quiz_1150119.vo.QuestionVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;

@Service
public class QuizService {
		
	//物件、字串轉換工具
	private ObjectMapper mapper=new ObjectMapper();
	
	@Autowired
	private QuizDao quizDao;

	@Autowired
	private QuestionDao questionDao;

	/* 一個方法中若有使用到多個 Dao 或是同一個 Dao 有呼叫多次去對資料作變更(新增、修改、刪除)，
	 * 必須要用@Transactional，因為這些 Dao 的操作，都屬於同一次的操作，因此資料的變更要嘛全部成功，
	 * 不然就全部都不成功，回溯到尚未變更之前*/

	@Transactional
	public BasicRes create(CreateQuizReq req) {
		
		Quiz quiz=req.getQuiz();
		List<QuestionVo> questionVoList=req.getQuestionVoList();
		BasicRes check=checkDateAndType(quiz, questionVoList);
		if(check!=null)
		{
			return check;
		}
		
		//存到Quiz，因為id是流水號所以不用帶
		quizDao.insert(quiz.getTitle(), quiz.getDescription(), quiz.getStartDate(), quiz.getEndDate(), //
				quiz.isPublished());
		//取得Quiz最新的Id編號，
		int quizId=quizDao.getMaxId();
		for (QuestionVo vo : questionVoList) {
		//將List<String>傳換為String，因為MYSQL不能存List
		// 類別中都會有 toString() 這個方法，這裡不能使用 toString() 將 vo.getOptionsList()
		// 直接轉成字串，因為使用此方式轉換得到的字串無法再被轉回成原本的資料型態(基本資料型態除外)
			try {
				String options=mapper.writeValueAsString(vo.getOptionsList());
		//存入question
				questionDao.inesert(quizId, vo.getQuestionId(), vo.getQuestion(),
						vo.getType(), vo.isRequired(), options);
			} catch (Exception e) {
				return new BasicRes(ReplyMessage.OPTIONS_PARSER_ERROR.getCode(), //
						ReplyMessage.OPTIONS_PARSER_ERROR.getMessage());
			}
		}
		return new BasicRes(ReplyMessage.SUCCESS.getCode(), ReplyMessage.SUCCESS.getMessage());
	}
	
	private BasicRes checkDateAndType(Quiz quiz,List<QuestionVo> questionVoList)
	{
		
	    System.out.println("startDate: " + quiz.getStartDate());
	    System.out.println("endDate: " + quiz.getEndDate());
	    System.out.println("today: " + LocalDate.now());
		
		if (quiz.getStartDate().isAfter(quiz.getEndDate())) {
			return new BasicRes(ReplyMessage.START_DATE_IS_AFTER_END_DATE.getCode(),
					ReplyMessage.START_DATE_IS_AFTER_END_DATE.getMessage());
		}
		if (quiz.getStartDate().isBefore(LocalDate.now())) {
			return new BasicRes(ReplyMessage.START_DATE_IS_AFTER_TODAY_DATE.getCode(),
					ReplyMessage.START_DATE_IS_AFTER_TODAY_DATE.getMessage());
		}

		for (QuestionVo vo : questionVoList) {
			if (Type.check(vo.getType()) == false) {
				return new BasicRes(ReplyMessage.TYPE_ERROE.getCode(), ReplyMessage.TYPE_ERROE.getMessage());
			}
			//選擇題的狀況下一定要有選項
			//if vo是選擇類型&&選項是null或空=>回傳錯誤訊息
			if(Type.isChoice(vo.getType())&&CollectionUtils.isEmpty(vo.getOptionsList()))
			{
				return new BasicRes(ReplyMessage.OPTIONS_IS_EMPTY.getCode(),
						ReplyMessage.OPTIONS_IS_EMPTY.getMessage());
			}
		}
		return null;
	}
	
	public BasicRes update(UpdateQuizReq req) {
		int quizId=req.getQuiz().getId();
		List<QuestionVo> questionVoList=req.getQuestionVoList();

		//檢查
		if(quizId<=0)
		{
			return new BasicRes(ReplyMessage.QUIZ_ID_ERROR.getCode(),
					ReplyMessage.QUIZ_ID_ERROR.getMessage());
		}
		
		//檢查questionVo中的quizId是否有對應的quiz中的id
		for(QuestionVo vo:questionVoList)
		{
			if(vo.getQuizId()!=req.getQuiz().getId())
			{
				return new BasicRes(ReplyMessage.QUIZ_ID_ERROR.getCode(),
						ReplyMessage.QUIZ_ID_ERROR.getMessage());
			}
		}

		BasicRes check=checkDateAndType(req.getQuiz(), questionVoList);
		if(check!=null)
		{
			return check;
		}
		//檢查問券是否可以更新(問卷已發布&&start<today)
		if(quizDao.getPublishedQuizafter(quizId, LocalDate.now()) !=null)
		{
			//dao的結果不為null表有符合的資料
			//但因為更新所以不應該找到資料
			return new BasicRes(ReplyMessage.QUIZ_UPDATE_NOT_ALLOWED.getCode(),
					ReplyMessage.QUIZ_UPDATE_NOT_ALLOWED.getMessage());
		}
		//更新
		//1.更新問題
		quizDao.update(quizId, req.getQuiz().getTitle(), req.getQuiz().getDescription(),
				req.getQuiz().getStartDate(), req.getQuiz().getEndDate(), req.getQuiz().isPublished());
		//2.更新問卷:先刪除舊資料再新增更新後的資料，
		List<Integer> idList = new ArrayList<>();
		idList.add(quizId);
		questionDao.delete(idList);		
		for (QuestionVo vo : questionVoList) {
			//將List<String>傳換為String，因為MYSQL不能存List
			try {
				String options=mapper.writeValueAsString(vo.getOptionsList());
			//存入question
				questionDao.inesert(quizId, vo.getQuestionId(), vo.getQuestion(),
						vo.getType(), vo.isRequired(), options);
			} catch (Exception e) {
				return new BasicRes(ReplyMessage.OPTIONS_PARSER_ERROR.getCode(), //
						ReplyMessage.OPTIONS_PARSER_ERROR.getMessage());
			}
		}
		return new BasicRes(ReplyMessage.SUCCESS.getCode(), ReplyMessage.SUCCESS.getMessage());
	}
	
	public GetQuizListRes getList(boolean isFrotend) 
	{
		if(isFrotend)
		{
			//前台列表 =>取得已發布問卷
			return new GetQuizListRes(ReplyMessage.SUCCESS.getCode(), ReplyMessage.SUCCESS.getMessage(),//
					quizDao.getAllPublished());
		}
		return new GetQuizListRes(ReplyMessage.SUCCESS.getCode(), ReplyMessage.SUCCESS.getMessage(),//
				quizDao.getAll());
	}
	
	public GetQuestionListRes getQuestionsByQuizId(int quizId)
	{
		if(quizId<=0)
		{
			return new GetQuestionListRes(ReplyMessage.QUIZ_ID_ERROR.getCode(),
					ReplyMessage.QUIZ_ID_ERROR.getMessage());
		}
		
		List<Question> questionList=questionDao.GetByQuizId(quizId);
		//把Question轉換成QuestionVo
		List<QuestionVo> voList=new ArrayList<>();
		for(Question item:questionList)
		{
			//把question的options(String)轉換為List<String>
			try {
				List<String> optionsList=mapper.readValue(item.getOptions(), new TypeReference<>(){});
				
				//把Question轉換成QuestionVo
				QuestionVo vo=new QuestionVo(quizId,item.getQuestionId(),item.getQuestion(),
						item.getType(),item.isRequired(),optionsList);
				
				//把專患後的每個vo新增到voList
				voList.add(vo);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
				return new GetQuestionListRes(ReplyMessage.OPTIONS_PARSER_ERROR.getCode(),
						ReplyMessage.OPTIONS_PARSER_ERROR.getMessage());
			}
		}
		
		return new GetQuestionListRes(ReplyMessage.SUCCESS.getCode(), 
				ReplyMessage.SUCCESS.getMessage(),voList);
	}

	@Transactional
	public BasicRes delete(List<Integer> quizIdList) 
	{
		quizDao.delete(quizIdList);
		questionDao.delete(quizIdList);
		return new BasicRes(ReplyMessage.SUCCESS.getCode(), 
				ReplyMessage.SUCCESS.getMessage());
	}
}
