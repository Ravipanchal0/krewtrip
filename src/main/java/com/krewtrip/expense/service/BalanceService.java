package com.krewtrip.expense.service;

import com.krewtrip.expense.dto.MemberBalanceResponse;
import com.krewtrip.expense.entity.Expense;
import com.krewtrip.expense.entity.ExpenseSplit;
import com.krewtrip.expense.repository.ExpenseRepository;
import com.krewtrip.expense.repository.ExpenseSplitRepository;
import com.krewtrip.settlement.entity.Settlement;
import com.krewtrip.settlement.repository.SettlementRepository;
import com.krewtrip.trip.entity.TripMember;
import com.krewtrip.trip.repository.TripMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BalanceService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final TripMemberRepository tripMemberRepository;
    private final SettlementRepository settlementRepository;

    public List<MemberBalanceResponse> getBalances(Long tripId){
        List<TripMember> tripMembers = tripMemberRepository.findByTripId(tripId);
        List<Expense> expenses = expenseRepository.findByTripIdOrderByExpenseDateDesc(tripId);
        List<Settlement> settlements = settlementRepository.findByTripIdOrderBySettledAtDesc(tripId);

        List<MemberBalanceResponse> balances = new ArrayList<>();

        for(TripMember tripMember : tripMembers){
            Long userId = tripMember.getUser().getId();
            BigDecimal totalPaid = expenses.stream()
                    .filter(e->e.getPayerBy().getId().equals(userId))
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<ExpenseSplit> splits = expenseSplitRepository.findByExpenseTripIdAndUserId(tripId, userId);

            BigDecimal totalShare = splits.stream()
                    .filter(e->e.getUser().getId().equals(userId))
                    .map(ExpenseSplit::getShareAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal settlementsSent = settlements.stream()
                    .filter(e->e.getPayer().getId().equals(userId))
                    .map(Settlement::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal settlementsReceived = settlements.stream()
                    .filter(e->e.getPayee().getId().equals(userId))
                    .map(Settlement::getAmount)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);

            BigDecimal netBalance = totalPaid
                    .subtract(totalShare)
                    .add(settlementsSent)
                    .subtract(settlementsReceived);

            balances.add(new MemberBalanceResponse(
                    userId,
                    tripMember.getUser().getFullName(),
                    totalPaid,
                    totalShare,
                    settlementsSent,
                    settlementsReceived,
                    netBalance
            ));
        }
        return balances;
    }
}
