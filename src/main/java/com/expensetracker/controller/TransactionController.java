package com.expensetracker.controller;
import com.expensetracker.dto.*;
import com.expensetracker.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/transactions")
public class TransactionController {
 private final TransactionService service;
 public TransactionController(TransactionService service){this.service=service;}
 @GetMapping public List<TransactionResponse> getAll(@AuthenticationPrincipal UserDetails user){return service.getAllTransactions(user.getUsername());}
 @GetMapping("/summary") public TransactionSummaryResponse summary(@AuthenticationPrincipal UserDetails user){return service.getSummary(user.getUsername());}
 @PostMapping public ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest request,@AuthenticationPrincipal UserDetails user){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.createTransaction(request,user.getUsername()));
 }
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id,@AuthenticationPrincipal UserDetails user){
  service.deleteTransaction(id,user.getUsername());return ResponseEntity.noContent().build();
 }
}