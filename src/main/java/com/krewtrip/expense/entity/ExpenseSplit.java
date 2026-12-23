package com.krewtrip.expense.entity;

import com.krewtrip.common.entity.Auditable;
import com.krewtrip.user.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "expense_split", uniqueConstraints = {
        @UniqueConstraint(name = "uk_expense_split_expense_user", columnNames = {"expense_id", "user_id"})
})
public class ExpenseSplit extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "share_amount", nullable = false, precision=12,scale=2)
    @Min(0)
    private BigDecimal shareAmount;
}
