package com.zivora.Repository;

import com.zivora.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<CustomerOrder> findByOrderNumberAndUser_Id(String orderNumber, Long userId);
}
