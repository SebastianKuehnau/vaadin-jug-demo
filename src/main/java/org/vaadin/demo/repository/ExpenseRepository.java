package org.vaadin.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.vaadin.demo.data.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
}
