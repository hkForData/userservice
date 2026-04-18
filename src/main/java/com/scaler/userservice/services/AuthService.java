package com.scaler.userservice.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scaler.userservice.clients.KafkaProducerClient;
import com.scaler.userservice.dtos.EmailDto;
import com.scaler.userservice.exceptions.UserAlreadyExistException;
import com.scaler.userservice.exceptions.UserNotFoundException;
import com.scaler.userservice.exceptions.WrongPasswordException;
import com.scaler.userservice.models.Session;
import com.scaler.userservice.models.User;
import com.scaler.userservice.repositories.SessionRepositories;
import com.scaler.userservice.repositories.UserRepositories;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class AuthService {
    private UserRepositories userRepositories;
    private SessionRepositories sessionRepositories;
    private BCryptPasswordEncoder passwordEncoder;
    //private SecretKey secretKey = Jwts.SIG.HS256.key().build();
    private KafkaProducerClient kafkaProducerClient;
    private SecretKey secretKey = Keys.hmacShaKeyFor("mysecretkeymysecretkeyqmysecretkeymysecretkey".getBytes(StandardCharsets.UTF_8));
    public AuthService(UserRepositories userRepositories, BCryptPasswordEncoder passwordEncoder, SessionRepositories sessionRepositories, KafkaProducerClient kafkaProducerClient) {
        this.userRepositories = userRepositories;
        this.passwordEncoder = passwordEncoder;
        this.sessionRepositories = sessionRepositories;
        this.kafkaProducerClient = kafkaProducerClient;
    }
    public Boolean signUp(String email, String password) throws UserAlreadyExistException {
        if(userRepositories.findByEmail(email).isPresent()){
            throw new UserAlreadyExistException("User with email " + email + " already exists");
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        userRepositories.save(user);
        try {
                EmailDto emailDto = new EmailDto();
                emailDto.setTo(email);
                emailDto.setSubject("Welcome to our service");
                emailDto.setBody("Thank you for signing up to our service");
                emailDto.setFrom("abc@gmail.com");
                // create ObjectMapper instance to serialize emailDto
                ObjectMapper mapper = new ObjectMapper();
                kafkaProducerClient.sendMessage("user-signedIn", mapper.writeValueAsString(emailDto));
        }
        catch (JsonProcessingException e){
            System.out.println("Error sending email to kafka topic: " + e.getMessage());
        }
        return true;
    }
    public String login(String email, String password) throws UserNotFoundException {
        Optional<User> userOptional = userRepositories.findByEmail(email);
        if(userOptional.isEmpty()){
            throw new UserNotFoundException("User with email " + email + " not found");
        }
        boolean matches = passwordEncoder.matches(password, userOptional.get().getPassword());
        if(!matches){
            throw new WrongPasswordException("Wrong password");
        }
        else{
            String token = createJwtToken(userOptional.get().getId(),
                    userOptional.get().getEmail(),
                    new ArrayList<>());
            Session session = new Session();
            session.setToken(token);
            session.setUser(userOptional.get());
            session.setExpiresAt(getCurrentDatePlus30DaysCalendar());
            session.setSessionStatus(com.scaler.userservice.models.SessionStatus.ACTIVE);
            sessionRepositories.save(session);
            return token;
        }
    }
    private String createJwtToken(Long userId, String email, List<String> roles)
    {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("roles", roles);
        claims.put("email", email);
        String token = Jwts.builder()
                .claims(claims)
                .expiration(getCurrentDatePlus30DaysCalendar())
                .issuedAt(new Date())
                .signWith(secretKey)
                .compact();
        return token;
    }
    public static Date getCurrentDatePlus30DaysCalendar() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 30);
        return cal.getTime();
    }
    public Boolean validateToken(String token){
        try{
            Jws<Claims> claims= Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseClaimsJws(token);
            Date expiryDate = claims.getBody().getExpiration();
            Long userId = claims.getPayload().get("userId", Long.class);
        }
        catch (Exception e){
            throw new RuntimeException("Invalid token");
        }
        return true;
    }
}
