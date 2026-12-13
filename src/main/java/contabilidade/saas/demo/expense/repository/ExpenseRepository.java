package contabilidade.saas.demo.expense.repository;

import contabilidade.saas.demo.expense.entity.Expense;
import contabilidade.saas.demo.expense.entity.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {
    @Query("""
            select e from Expense e
            where e.user.id = :userId
              and (:fromDate is null or e.expenseDate >= :fromDate)
              and (:toDate is null or e.expenseDate <= :toDate)
              and (:category is null or e.category = :category)
            order by e.expenseDate desc, e.createdAt desc
            """)
    Page<Expense> findUserExpenses(UUID userId, LocalDate fromDate, LocalDate toDate,
                                   ExpenseCategory category, Pageable pageable);

    Optional<Expense> findByIdAndUserId(UUID id, UUID userId);

    @Query("select year(e.expenseDate), month(e.expenseDate), sum(e.amount) from Expense e "
            + "where e.user.id = :userId and e.expenseDate between :fromDate and :toDate "
            + "group by year(e.expenseDate), month(e.expenseDate) "
            + "order by year(e.expenseDate), month(e.expenseDate)")
    List<Object[]> sumByMonth(UUID userId, LocalDate fromDate, LocalDate toDate);

    @Query("select e.category, sum(e.amount) from Expense e "
            + "where e.user.id = :userId and e.expenseDate between :fromDate and :toDate "
            + "group by e.category order by e.category")
    List<Object[]> sumByCategory(UUID userId, LocalDate fromDate, LocalDate toDate);
}
