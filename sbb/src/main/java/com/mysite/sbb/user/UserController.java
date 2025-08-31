package com.mysite.sbb.user;

import com.mysite.sbb.Mail.MailService;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.crypto.password.PasswordEncoder; // PasswordEncoder import 추가

@RequiredArgsConstructor
@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private MailService mailService;
    private final PasswordEncoder passwordEncoder; // PasswordEncoder 주입

    @GetMapping("/signup")
    public String signup(UserCreateForm userCreateForm){
        return "signup_form";
    }

    @PostMapping("/signup")
    public String signup(@Valid UserCreateForm userCreateForm, BindingResult bindingResult){
        if(bindingResult.hasErrors()){
            return "signup_form";
        }

        if(!userCreateForm.getPassword1().equals(userCreateForm.getPassword2())){
            bindingResult.rejectValue("password2","passwordInCorrect",
                    "2개의 패스워드가 일치하지 않습니다."
                    );
            return "signup_form";
        }

        try{
            userService.create(userCreateForm.getUsername(),
                    userCreateForm.getEmail(), userCreateForm.getPassword1());
        }catch (DataIntegrityViolationException e){
            e.printStackTrace();;
            bindingResult.reject("signupFailed","이미 등록된 사용자입니다.");
            return "signup_form";
        } catch (Exception e) {
            e.printStackTrace();
            bindingResult.reject("singupFailed",e.getMessage());
            return "signup_form";
        }

        return "redirect:/";
    }

    @GetMapping("/login")
    public String login(){
        return "login_form";
    }

    @GetMapping("/logout")
    public String logout(){
        return "redirect:/";
    }

    /* 비밀번호 찾기 화면을 보여주는 GET 요청 핸들러
    *  @return 비밀번호 찾기 템플릿 파일 이름
    * */
    @GetMapping("/find-password")
    public String findPasswordForm(){
        return "/find_password";
    }


    //비밀번호 찾기 (임시 비밀번호 발급) API
    @PostMapping("/find-password")
    public ResponseEntity<String> findPassword(@RequestParam String email){
       try{
           SiteUser user = userService.findByEmail(email);
           String tempPassword = mailService.sendTempPassword(email);
           userService.modifyPassword(user, tempPassword);
           return ResponseEntity.ok("임시 비밀번호가 이메일로 발송되었습니다.");
       }catch (Exception e){
           return ResponseEntity.badRequest().body("이메일 주소를 찾을 수 없습니다. ");
       }
    }

    @GetMapping("/change-password")
    public String changePassword(){
        return "change_password";
    }

    //비밀번호 변경 API
    @PostMapping("/change-password")
    public  ResponseEntity<String> changePassword(@RequestParam String username,
                                                    @RequestParam String currentPassword,
                                                    @RequestParam String newPassword){
        try{
            SiteUser user = userService.getUser(username);
            //기존 비밀번호 검증 로직 추가 필요
            //passwordEncoder.matches()를 사용하여 평문 비밀번호와 암호화된 비밀번호를 비교합니다.
            System.out.println(user.getPassword() + "비밀번호 확인 ");
            System.out.println(currentPassword + "비밀번호 확인2 ");
            if(!passwordEncoder.matches(currentPassword,user.getPassword())){
                return ResponseEntity.badRequest().body("현재 비밀번호가 일치하지 않습니다.");
            }
            userService.modifyPassword(user,newPassword);
            return ResponseEntity.ok("비밀번호가 성공적으로 변경되었습니다. ");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("비밀번호 변경에 실패했습니다.");
        }
    }
}
