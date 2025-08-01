package com.example.user_service.service;


import com.example.user_service.Repository.TokenRepository;
import com.example.user_service.Repository.UserRepository;
import com.example.user_service.dtos.SendEmailEventDto;
import com.example.user_service.exceptions.InvalidTokenException;
import com.example.user_service.models.Token;
import com.example.user_service.models.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;

import java.util.Optional;

@Service
public class UserService {
    private UserRepository userRepository;
    private TokenRepository tokenRepository;
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private KafkaTemplate<String, String> kafkaTemplate;
    private ObjectMapper objectMapper;



    public UserService(UserRepository userRepository,
                       TokenRepository tokenRepository,
                       BCryptPasswordEncoder bCryptPasswordEncoder,
                       KafkaTemplate<String,String> kafkaTemplate,
                       ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.kafkaTemplate=kafkaTemplate;
        this.objectMapper=objectMapper;
    }

    public Token login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if(optionalUser.isEmpty()){
            //if user is not present in the DB then redirect them to signup
            return null;


        }

        User user =optionalUser.get();


        if(!bCryptPasswordEncoder.matches((password),user.getPassword())){

            return null;
        }

        Token token = new Token();
        token.setUser(user);
        LocalDate localDate = LocalDate.now().plusDays(30);
        Date expiryDate = Date.from(localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());

//        Calendar calendar = Calendar.getInstance();
//        calendar.add(Calendar.DAY_OF_MONTH, 30);

        token.setExpiryAt(expiryDate);
        token.setValue(RandomStringUtils.randomAlphanumeric(128));
        return tokenRepository.save(token);


    }


    public User signup(String name, String email, String password) throws JsonProcessingException {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            //if user is already present in the DB then redirect them to login

        }
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        //user Bcrypt passwordEncoder to hash the password


        user.setPassword(bCryptPasswordEncoder.encode(password));

        user = userRepository.save(user);
        SendEmailEventDto eventDto = new SendEmailEventDto();
        eventDto.setEmail(email);
        eventDto.setSubject("Welcome to Chinmay Service");
        eventDto.setBody("Welcome to Chinmay Service");

        kafkaTemplate.send("sendEmailEvent",
                objectMapper.writeValueAsString(eventDto));


             return user;

    }


    public User validateToken(String tokenValue) throws InvalidTokenException {
        // Logic to validate the token
        //Token should be present in the DB,and expiry time > current time.
        Optional<Token> tokenOptional = tokenRepository.findByValueAndExpiryAtAfter(tokenValue,new Date());

        if (tokenOptional.isEmpty()) {

            throw new InvalidTokenException("Token is invalid or expired, Please try to login again");

        }


        return tokenOptional.get().getUser();




    }
}
