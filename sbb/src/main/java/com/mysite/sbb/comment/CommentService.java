package com.mysite.sbb.comment;

import com.mysite.sbb.DataNotFoundException;
import com.mysite.sbb.answer.Answer;
import com.mysite.sbb.user.SiteUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public Comment getComment(Integer id){
        Optional<Comment> comment = this.commentRepository.findById(id);
        if(comment.isPresent()){
            return comment.get();
        }
        else{
            throw new DataNotFoundException("comment not found");
        }
    }

    //답변과 작성자를 매개변수를 받아 댓글을 생성합니다.
    public Comment create(Answer answer, String content, SiteUser user){
        Comment c = new Comment();
        c.setContent(content);
        c.setCreateDate(LocalDateTime.now());
        c.setAuthor(user);
        c.setAnswer(answer);//댓글이 속한 답변을 설정합니다.
        this.commentRepository.save(c);
        return c;
    }

    public void modify(Comment comment, String content){
        comment.setContent(content);
        comment.setCreateDate(LocalDateTime.now());
        this.commentRepository.save(comment);
    }

    public void delete(Comment comment){
        this.commentRepository.delete(comment);
    }

}
