package org.vaadin.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.vaadin.demo.data.Customer;

public interface CustomerRepository extends
        JpaRepository<Customer, Long>, JpaSpecificationExecutor<Customer> {
}
