package com.pedro.budget.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pedro.budget.dto.PersonSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.pedro.budget.entity.Person;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonRepository extends JpaRepository<Person, UUID> {
    Optional<Person> findByNameAndUserId(String name, UUID userId);

    Page<Person> findByUserId(UUID userId, Pageable pageable);

    Optional<Person> findByIdAndUserId(UUID id, UUID userId);

    @Query("""
        select p from Person p
            where p.user.id = :userId
                and (lower(p.name) like lower(concat('%', :q, '%'))
                    or (lower(p.email) like lower(concat('%', :q, '%'))))
    """)
    List<Person> search(@Param("userId") UUID userId, @Param("q") String q);

    @Query(
            value = """
                select new com.pedro.budget.dto.PersonSummaryResponse(
                    p.id,
                    p.name,
                    p.email,
                    p.relationship,
                    count(t.id),
                    cast(coalesce(sum(case when t.transactionType = com.pedro.budget.enums.TransactionType.INCOME then t.amount else 0L end), 0L) as Long),
                    cast(coalesce(sum(case when t.transactionType = com.pedro.budget.enums.TransactionType.EXPENSE then t.amount else 0L end), 0L) as Long),
                    cast(coalesce(sum(case when t.transactionType = com.pedro.budget.enums.TransactionType.CREDIT_EXPENSE then t.amount else 0L end), 0L) as Long),
                    cast(coalesce(sum(t.amount), 0L) as Long)
                )
                from Person p
                left join Transaction t
                    on t.person = p
                        and t.user.id = :userId
                        and (:month is null or extract(month from t.date) = :month)
                        and (:year is null or extract(year from t.date) = :year)
                            where p.user.id = :userId
                                group by p.id, p.name, p.email, p.relationship
            """,
            countQuery = """
                select count(p)
                    from Person p
                        where p.user.id = :userId
            """
    )
    Page<PersonSummaryResponse> findSummaryById(@Param("userId") UUID userId,
                                                @Param("month") Integer month,
                                                @Param("year") Integer year,
                                                Pageable pageable);
}
