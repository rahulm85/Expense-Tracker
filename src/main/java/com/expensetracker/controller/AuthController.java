package com.expensetracker.controller;
import com.expensetracker.dto.*;
import com.expensetracker.model.AppUser;
import com.expensetracker.service.AppUserService;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AppUserService users; private final AuthenticationManager manager;
 private final SecurityContextRepository contexts; private final SessionAuthenticationStrategy sessions;
 public AuthController(AppUserService users,AuthenticationManager manager,SecurityContextRepository contexts,SessionAuthenticationStrategy sessions){
  this.users=users;this.manager=manager;this.contexts=contexts;this.sessions=sessions;
 }
 @GetMapping("/csrf") public Map<String,String> csrf(CsrfToken token){return Map.of("token",token.getToken());}
 @PostMapping("/register") public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request){
  AppUser user=users.register(request);return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(user.getEmail()));
 }
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request,HttpServletRequest req,HttpServletResponse res){
  Authentication auth;
  try{auth=manager.authenticate(new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(Locale.ROOT),request.password()));}
  catch(BadCredentialsException ex){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");}
  sessions.onAuthentication(auth,req,res);
  SecurityContext context=SecurityContextHolder.createEmptyContext();context.setAuthentication(auth);SecurityContextHolder.setContext(context);
  contexts.saveContext(context,req,res);
  return new AuthResponse(auth.getName(),"Login successful");
 }
 @GetMapping("/me") public UserResponse me(@AuthenticationPrincipal UserDetails user){return new UserResponse(user.getUsername());}
 @PostMapping("/logout") public ResponseEntity<Void> logout(HttpServletRequest req,HttpServletResponse res,Authentication auth){
  new SecurityContextLogoutHandler().logout(req,res,auth);return ResponseEntity.noContent().build();
 }
}