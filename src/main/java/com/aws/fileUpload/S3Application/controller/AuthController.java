package com.aws.fileUpload.S3Application.controller;
import com.aws.fileUpload.S3Application.security.JwtService; import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private static final String USER="aliflodi@gmail.com", PASS="notroot";
    private final JwtService jwt;
    private final PasswordEncoder encoder;
    public AuthController(JwtService j,PasswordEncoder e)
    {
        jwt=j;
        encoder=e;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest r)
    {
        if(!USER.equals(r.username())||!encoder.matches(r.password(),encoder.encode(PASS)))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password");
        return new LoginResponse(jwt.createToken(USER),"Bearer");
    }

    public record LoginRequest(String username,String password){

    }

    public record LoginResponse(String accessToken,String tokenType){}

}
