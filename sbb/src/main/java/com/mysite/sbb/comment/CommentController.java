package com.mysite.sbb.comment;

import com.mysite.sbb.answer.Answer;
import com.mysite.sbb.answer.AnswerService;
import com.mysite.sbb.user.SiteUser;
import com.mysite.sbb.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@RequestMapping("/comment")
@RequiredArgsConstructor
@Controller
public class CommentController {

    private final AnswerService answerService;
    private final CommentService commentService;
    private final UserService userService;

    //댓글 생성 폼을 처리하는 메서드
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/create/{id}")
    public String commentCreate(Model model, @PathVariable("id") Integer id,
                                @Valid CommentForm commentForm, BindingResult bindingResult,
                                @RequestParam Integer questionId, Principal principal){

        Answer answer = this.answerService.getAnswer(id);
        SiteUser siteUser = this.userService.getUser(principal.getName());

        if(bindingResult.hasErrors()){
            model.addAttribute("answer",answer);
            return "question_detail";
        }

        Comment comment = this.commentService.create(answer, commentForm.getContent(),siteUser);
        return String.format("redirect:/question/detail/%s#answer_%s",questionId,answer.getId());


    }

    //댓글 수정 폼을 처리하는 메서드
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/modify/{id}")
    public String modifyComment(@Valid CommentForm commentForm, BindingResult bindingResult,
                                @PathVariable("id") Integer id, Principal principal){
        if(bindingResult.hasErrors()){
            return "comment_form";
        }

        Comment comment = this.commentService.getComment(id);
        if(!comment.getAuthor().getUsername().equals(principal.getName())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "수정 권한이 없습니다.");
        }

        this.commentService.modify(comment, commentForm.getContent());
        return String.format("redirect:/question/detail/%s#answer_%s",comment.getAnswer().getQuestion().getId(),
                comment.getAnswer().getId());
    }

    //댓글 삭제를 처리하는 메서드
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/delete/{id}")
    public String deleteComment(Principal principal, @PathVariable("id") Integer id){
        Comment comment = this.commentService.getComment(id);
        if(!comment.getAuthor().getUsername().equals(principal.getName())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"삭제 권한이 없습니다.");
        }

        this.commentService.delete(comment);
        return String.format("redirect:/question/detail/%s#comment_%s",comment.getAnswer().getQuestion().getId(),
                comment.getAnswer().getId());
    }
}
