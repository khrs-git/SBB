package com.mysite.sbb.question;

import com.mysite.sbb.DataNotFoundException;
import com.mysite.sbb.user.SiteUser;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import com.mysite.sbb.answer.Answer; // Add this line

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public List<Question> getList(){
        return this.questionRepository.findAll();
    }

    public Page<Question> getList(int page, String kw){
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = (Pageable) PageRequest.of(page,10, Sort.by(sorts));
        Specification<Question> spec = search(kw);
        return this.questionRepository.findAllByKeyword(kw, pageable);
    }

    public Question getQuestion(Integer id){
        Optional<Question> question = this.questionRepository.findById(id);
        if(question.isPresent()){

            Question q = question.get();


            //답변 리스트를 추천수 (voter.size()) 기준으로 내림차순 정렬
            q.getAnswerList().sort(
                    Comparator.comparingInt(answer->
                            ( ((Answer) answer).getVoter() == null ) ? 0 : ((Answer) answer).getVoter().size()
                    ).reversed());
            return q;
        }else {
            throw new DataNotFoundException("question not found");
        }
    }

    public Question create(String subject,String content){
        Question q = new Question();
        q.setSubject(subject);
        q.setContent(content);
        q.setCreateDate(LocalDateTime.now());
        return q;
    }

    public void create(String subject, String content, SiteUser user){
        Question q = new Question();
        q.setSubject(subject);
        q.setContent(content);
        q.setCreateDate(LocalDateTime.now());
        q.setAuthor(user);
        this.questionRepository.save(q);
    }

    public void saveAll(List<Question> questions){
        this.questionRepository.saveAll(questions);
    }

    public void modify(Question question,String subject,String content){
        question.setSubject(subject);
        question.setContent(content);
        question.setModifyDate(LocalDateTime.now());
        this.questionRepository.save(question);
    }

    public void delete(Question question){
        this.questionRepository.delete(question);
    }

    public void vote(Question question, SiteUser siteUser){
        question.getVoter().add(siteUser);
        this.questionRepository.save(question);
    }

    private Specification<Question> search(String kw){
        return new Specification<Question>() {
            private static final long serialVersionUID = 1L;
            @Override
            public Predicate toPredicate(Root<Question> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                query.distinct(true); //중복을 제거
                Join<Question,SiteUser> u1 = root.join("author",JoinType.LEFT);
                Join<Question, Answer> a = root.join("answerList",JoinType.LEFT);
                Join<Answer,SiteUser> u2 = a.join("author",JoinType.LEFT);
                return criteriaBuilder.or(criteriaBuilder.like(root.get("subject"),"%" + kw + "%"), //제목
                        criteriaBuilder.like(root.get("content"),"%" + kw + "%"), //내용
                        criteriaBuilder.like(u1.get("username"),"%" + kw + "%"),    //질문 작성자
                        criteriaBuilder.like(a.get("content"),"%" + kw + "%"),  //답변 내용
                        criteriaBuilder.like(u2.get("username"),"%" + kw + "%"));   //답변 작성자
            }
        };
    }
}
