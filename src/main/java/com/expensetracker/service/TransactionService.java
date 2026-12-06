package com.expensetracker.service;
import com.expensetracker.dto.*;
import com.expensetracker.model.*;
import com.expensetracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Service @Transactional(readOnly=true)
public class TransactionService {
 private final TransactionRepository transactions; private final AppUserRepository users;
 public TransactionService(TransactionRepository transactions,AppUserRepository users){this.transactions=transactions;this.users=users;}
 public List<TransactionResponse> getAllTransactions(String email){
  AppUser user=getUser(email);
  return transactions.findAllByUser_IdOrderByTransactionDateDesc(user.getId()).stream().map(TransactionResponse::from).toList();
 }
 @Transactional public TransactionResponse createTransaction(TransactionRequest request,String email){
  AppUser user=getUser(email);
  Transaction transaction=new Transaction(request.description().trim(),request.amount(),request.type(),
   request.transactionDate()==null?LocalDateTime.now():request.transactionDate(),user);
  return TransactionResponse.from(transactions.save(transaction));
 }
 @Transactional public void deleteTransaction(Long id,String email){
  AppUser user=getUser(email);
  if(transactions.deleteByIdAndUser_Id(id,user.getId())==0)
   throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found");
 }
 public TransactionSummaryResponse getSummary(String email){
  AppUser user=getUser(email);
  var totals=transactions.findTotalsByUserId(user.getId());
  BigDecimal income=totals==null||totals.getTotalIncome()==null?BigDecimal.ZERO:totals.getTotalIncome();
  BigDecimal expense=totals==null||totals.getTotalExpense()==null?BigDecimal.ZERO:totals.getTotalExpense();
  return new TransactionSummaryResponse(income,expense,income.subtract(expense));
 }
 private AppUser getUser(String email){
  return users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User session is invalid"));
 }
}