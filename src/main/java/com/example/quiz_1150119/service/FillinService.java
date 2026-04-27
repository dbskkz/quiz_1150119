package com.example.quiz_1150119.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.quiz_1150119.Entity.Fillin;
import com.example.quiz_1150119.Entity.Question;
import com.example.quiz_1150119.Entity.User;
import com.example.quiz_1150119.constants.ReplyMessage;
import com.example.quiz_1150119.constants.Type;
import com.example.quiz_1150119.dao.FillinDao;
import com.example.quiz_1150119.dao.QuestionDao;
import com.example.quiz_1150119.dao.QuizDao;
import com.example.quiz_1150119.dao.UserDao;
import com.example.quiz_1150119.request.FillinReq;
import com.example.quiz_1150119.respose.BasicRes;
import com.example.quiz_1150119.respose.FeedbackRes;
import com.example.quiz_1150119.respose.StatisticsRes;
import com.example.quiz_1150119.vo.AnswersVo;
import com.example.quiz_1150119.vo.FeedbackVo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;

@Service
public class FillinService {

	// 物件、字串轉換工具
	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private QuizDao quizDao;

	@Autowired
	private QuestionDao questionDao;

	@Autowired
	private FillinDao fillinDao;

	@Autowired
	private UserDao userDao;

	@Transactional
	public BasicRes fill(FillinReq req)//
	{
		int quizId = req.getQuizId();

		LocalDate today = LocalDate.now();
		// 透過SQL檢查問卷是否有效
		if (quizDao.getPublishedQuizBetween(quizId, today) == null) {
			return new BasicRes(ReplyMessage.QUIZ_NOT_FOUND.getCode(), //
					ReplyMessage.QUIZ_NOT_FOUND.getMessage());
		}

		// 把answersVo轉成Map
		Map<Integer, List<String>> voMap = new HashMap<>();
		for (AnswersVo answersVo : req.getAnswersVoList()) {
			voMap.put(answersVo.getQuestionId(), answersVo.getAnswersList());
		}

		List<Question> questionList = questionDao.GetByQuizId(quizId);
		for (Question question : questionList) {
			// 檢查必填是否有答案
			if (question.isRequired() && !voMap.containsKey(question.getQuestionId())) {
				return new BasicRes(ReplyMessage.ANSWER_IS_REQUIRED.getCode(), //
						ReplyMessage.ANSWER_IS_REQUIRED.getMessage());
			}

			List<String> answersList = voMap.get(question.getQuestionId());
			System.out.println("questionId: " + question.getQuestionId() + ", answersList: " + answersList);

			//剩餘的(非必填)是 null 或 是空陣列，就跳過這題繼續下一題
			if (answersList == null || answersList.isEmpty()) continue;
			
			// 檢查單選是否有多個選項
			if (Type.isSingleType(question.getType()) && answersList.size() > 1) {
				return new BasicRes(ReplyMessage.ONLY_ONE_ANSWERS.getCode(), //
						ReplyMessage.ONLY_ONE_ANSWERS.getMessage());
			}
			// 檢查選擇類型的答案是否為選項 =>用答案和選項比對
			try {
				//不是選擇題就跳過檢查
				if (!Type.isChoice(question.getType())) {
					continue;
				}
				// 1.先把Question中的options字串轉換成List<String>
				// 因為寫進DB的字串值就是由List<String>轉換而來的
				List<String> optionsList = mapper.readValue(question.getOptions(), new TypeReference<>() {
				});
				// 2.拿答案跟選項比對
				/* 大集合.containsAll(要比對的小集合) */
				if (!optionsList.containsAll(answersList)) {
					return new BasicRes(ReplyMessage.OPTIONS_ANSWERS_MISMATCH.getCode(), //
							ReplyMessage.OPTIONS_ANSWERS_MISMATCH.getMessage());
				}
			} catch (Exception e) {
				return new BasicRes(ReplyMessage.OPTIONS_PARSER_ERROR.getCode(), //
						ReplyMessage.OPTIONS_PARSER_ERROR.getMessage());
			}
		}
		// 寫入DB，使用spring data jpa的save()
		/*
		 * spring data jpa的save(): 新增與更新都使用此方法，因此執行時先利用PK查詢是否存在 若存在就執行更新，不存在就執行新增
		 */
		for (AnswersVo vo : req.getAnswersVoList()) {
			// 先把vo中的List<String> answersList轉成字串
			try {
				String str = mapper.writeValueAsString(vo.getAnswersList());
				Fillin fillin = new Fillin(quizId, vo.getQuestionId(), req.getEmail(), str, today);
				fillinDao.save(fillin);
			} catch (Exception e) {
				return new BasicRes(ReplyMessage.ANSWERS_PARSER_ERROR.getCode(), //
						ReplyMessage.ANSWERS_PARSER_ERROR.getMessage());
			}
		}
		
		return new BasicRes(ReplyMessage.SUCCESS.getCode(), //
				ReplyMessage.SUCCESS.getMessage());
	}

	public FeedbackRes feedback(int quizId) {
		if (quizId <= 0) {
			return new FeedbackRes(ReplyMessage.QUIZ_ID_ERROR.getCode(), //
					ReplyMessage.QUIZ_ID_ERROR.getMessage());
		}
		// fillinList=>一題一筆資料，email會重複(一個人會填多題)
		List<Fillin> fillinList = fillinDao.getByQuizId(quizId);
		// 存放整理過的資料(將fillinList的email整合)
		Map<String, List<AnswersVo>> map = new HashMap<>();
		Map<String, LocalDate> datemap = new HashMap<>();
		// 將email和所有使用者在同一張問卷的填答 轉乘mapper
		for (Fillin fillin : fillinList) {
			// answers字串轉乘List<String>
			try {
				// 產生儲存題目+答案的集合
				List<AnswersVo> answersVoList = new ArrayList<>();
				// 將答案轉成字串
				List<String> answersList = mapper.readValue(fillin.getAnswers(), new TypeReference<>() {
				});
				// 將答案跟題目兜在一起
				AnswersVo vo = new AnswersVo(fillin.getQuestionId(), answersList);
				// 先查看map的key(email)是否已存在
				if (map.containsKey(fillin.getEmail())) {
					answersVoList = map.get(fillin.getEmail());
					// map中的email已存在=>取出map儲存之answersVoList
					// map中的email不存在=>使用上面new的answersVoList
					answersVoList = map.get(fillin.getEmail());
				}
				answersVoList.add(vo);
				map.put(fillin.getEmail(), answersVoList);
				// 紀錄填寫問題給後續使用
				datemap.put(fillin.getEmail(), fillin.getFillinDate());
			} catch (Exception e) {
				return new FeedbackRes(ReplyMessage.ANSWERS_PARSER_ERROR.getCode(), //
						ReplyMessage.ANSWERS_PARSER_ERROR.getMessage());
			}
			map.put(fillin.getEmail(), null);
		}
		// 取user
		List<FeedbackVo> feedbackVoList = new ArrayList<>();
		/* 遍歷對象不是 fillinList 而是 Map<String,
		 *  List<AnswersVo>> map，兩者的差異在於 map 已經是整理過後的資料
		 */
		for (String email : map.keySet()) {
			User user = userDao.getByEmail(email);
			FeedbackVo vo = new FeedbackVo(user, map.get(email), datemap.get(email));
			feedbackVoList.add(vo);

		}
		return new FeedbackRes(ReplyMessage.SUCCESS.getCode(), //
				ReplyMessage.SUCCESS.getMessage(), quizId, feedbackVoList);
	}

	public StatisticsRes statistics(int quizId) {
		if (quizId <= 0) {
			return new StatisticsRes(ReplyMessage.QUIZ_ID_ERROR.getCode(), //
					ReplyMessage.QUIZ_ID_ERROR.getMessage());
		}
		// fillinList=>一題一筆資料，email會重複(一個人會填多題)
		List<Fillin> fillinList = fillinDao.getByQuizId(quizId);

		// 將問題和所有答案整合
		Map<Integer, List<String>> quesIdAnswerMap = new HashMap<>();

		for (Fillin fillin : fillinList) {
			try {
				List<String> answersList = new ArrayList<>();
				// map中questionId已存在=>取除其他人的填答
				// map中questionId不存在=>使用新的answersList
				if (quesIdAnswerMap.containsKey(fillin.getQuestionId())) {
					answersList = quesIdAnswerMap.get(fillin.getQuestionId());
				}
				answersList.add(mapper.readValue(fillin.getAnswers(), new TypeReference<>() {
				}));
			} catch (Exception e) {
				return new StatisticsRes(ReplyMessage.ANSWERS_PARSER_ERROR.getCode(), //
						ReplyMessage.ANSWERS_PARSER_ERROR.getMessage());
			}
		}
		List<AnswersVo> answersVoList = new ArrayList<>();
		for (Integer questionId : quesIdAnswerMap.keySet()) {
			answersVoList.add(new AnswersVo(questionId, quesIdAnswerMap.get(questionId)));
		}
		return new StatisticsRes(ReplyMessage.SUCCESS.getCode(), //
				ReplyMessage.SUCCESS.getMessage(), answersVoList);
	}

}
