package com.expensetracker.security;
import com.expensetracker.model.AppUser;
import com.expensetracker.repository.AppUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service
public class AppUserDetailsService implements UserDetailsService {
 private final AppUserRepository users;
 public AppUserDetailsService(AppUserRepository users){this.users=users;}
 @Override public UserDetails loadUserByUsername(String email){
  AppUser user=users.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("Invalid email or password"));
  return org.springframework.security.core.userdetails.User.withUsername(user.getEmail()).password(user.getPasswordHash()).roles("USER").build();
 }
}