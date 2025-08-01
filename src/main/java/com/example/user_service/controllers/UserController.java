package com.example.user_service.controllers;


import com.example.user_service.dtos.LoginRequestDto;
import com.example.user_service.dtos.SignupRequestDto;
import com.example.user_service.dtos.TokenDto;
import com.example.user_service.dtos.UserDto;
import com.example.user_service.exceptions.InvalidTokenException;
import com.example.user_service.models.Token;
import com.example.user_service.models.User;
import com.example.user_service.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenDto> login (@RequestBody LoginRequestDto requestDto){
      Token token= userService.login(
                      requestDto.getEmail(),
                      requestDto.getPassword()
      );
      if(token==null){
            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST);
      }

      TokenDto tokenDto = TokenDto.from(token);
      return new ResponseEntity<>(tokenDto,HttpStatus.OK);
    }
    @PostMapping("/signup")
    public UserDto signup (@RequestBody SignupRequestDto RequestDto) throws JsonProcessingException {
        User user =userService.signup(
                RequestDto.getName(),
                RequestDto.getEmail(),
                RequestDto.getPassword()
        );
        return UserDto.from(user);

    }

    @GetMapping("/validate/{tokenValue}")
    public ResponseEntity<UserDto> validateToken(@PathVariable("tokenValue") String tokenValue) throws InvalidTokenException {
        // Logic to validate the token
        User user = userService.validateToken(tokenValue);

        if (user==null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        return new ResponseEntity<>(
                UserDto.from(user),
                HttpStatus.OK
        );







    }

//    private UserDto from(User user){
//        if (user == null) {
//            return null;
//        }
//        UserDto userDto = new UserDto();
//
//        userDto.setName(user.getName());
//        userDto.setEmail(user.getEmail());
//        userDto.setUserId(user.getId());
//
//        userDto.setRoles(user.getRoles());
//        return userDto;
//
//    }

}
