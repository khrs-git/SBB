package com.mysite.sbb;

import com.mysite.sbb.answer.Answer;
import com.mysite.sbb.answer.AnswerRepository;
import com.mysite.sbb.question.Question;
import com.mysite.sbb.question.QuestionRepository;
import com.mysite.sbb.question.QuestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SbbApplicationTests {

	@Autowired
	private QuestionService questionService;

	@Transactional
	@Test
	@Commit
	void testJpa() {
		List<Question> questions = new ArrayList<>();
		for (int i = 1; i <= 300; i++){
			String subject = String.format("테스트 데이터입니다:[%03d]",i);
			String content = "내용무";
			Question question = questionService.create(subject,content);
			questions.add(question);
		}
		questionService.saveAll(questions);
	}

}
