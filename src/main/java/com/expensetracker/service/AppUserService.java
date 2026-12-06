package com.expensetracker.service;
import com.expensetracker.dto.RegisterRequest;
import com.expensetracker.model.AppUser;
import com.expensetracker.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;
@Service
public class AppUserService {
 private final AppUserRepository users; private final PasswordEncoder encoder;
 public AppUserService(AppUserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
 @Transactional public AppUser register(RegisterRequest request){
  String email=request.email().trim().toLowerCase(Locale.ROOT);
  if(users.existsByEmail(email))throw new ResponseStatusException(HttpStatus.CONFLICT,"An account with this email already exists");
  return users.save(new AppUser(email,encoder.encode(request.password())));
 }
}