package com.krewtrip.expense.service;

import com.krewtrip.expense.dto.CreateExpenseRequest;
import com.krewtrip.expense.dto.ExpenseSplitRequestDto;
import com.krewtrip.expense.entity.Expense;
import com.krewtrip.expense.entity.ExpenseSplit;
import com.krewtrip.expense.repository.ExpenseRepository;
import com.krewtrip.expense.repository.ExpenseSplitRepository;
import com.krewtrip.trip.entity.Trip;
import com.krewtrip.trip.repository.TripMemberRepository;
import com.krewtrip.trip.repository.TripRepository;
import com.krewtrip.user.entity.User;
import com.krewtrip.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository  expenseSplitRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;


    @Transactional
    public Expense createExpense(Long tripId, Long paidByUserId, CreateExpenseRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(()-> new RuntimeException("Trip not found"));

        if(!tripMemberRepository.existsByTripIdAndUserId(tripId,paidByUserId)){
            throw new IllegalArgumentException("Paid user is not a trip member");
        }

        BigDecimal splitTotal = BigDecimal.ZERO;
        Set<Long> userIds = new HashSet<>();

        for(ExpenseSplitRequestDto split: request.splits()){
            if(split.shareAmount().signum()<0){
                throw new IllegalArgumentException("Share amount must be greater than or equal to zero");
            }
            if(!userIds.add(split.userId())){
                throw new IllegalArgumentException("Duplicate user in expense split");
            }
            if(!tripMemberRepository.existsByTripIdAndUserId(tripId,split.userId())){
                throw new IllegalArgumentException("Split user is not a trip member");
            }

            splitTotal =  splitTotal.add(split.shareAmount());

        }
        if(splitTotal.compareTo(request.amount())!= 0){
            throw new IllegalArgumentException("Split total should equal to expense amount");
        }

        User paidByUser = userRepository.findById(paidByUserId)
                .orElseThrow(()-> new IllegalArgumentException("User not found"));


        Expense expense = new Expense();
        expense.setTrip(trip);
        expense.setPayerBy(paidByUser);
        expense.setTitle(request.title());
        expense.setDescription(request.description());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setExpenseDate(request.date());

        Expense savedExpense = expenseRepository.save(expense);

        for(ExpenseSplitRequestDto split: request.splits()){
            User splitUser = userRepository.findById(split.userId())
                    .orElseThrow(()-> new IllegalArgumentException("User not found"));

            ExpenseSplit expenseSplit = new ExpenseSplit();
            expenseSplit.setExpense(savedExpense);
            expenseSplit.setUser(splitUser);
            expenseSplit.setShareAmount(split.shareAmount());

            expenseSplitRepository.save(expenseSplit);
        }

        return savedExpense;
    }
}
