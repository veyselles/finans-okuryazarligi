package com.domain.repository;

import com.domain.model.entities.PortfolioSnapshot;
import com.domain.model.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {

    List<PortfolioSnapshot> findByUser(User user);

    List<PortfolioSnapshot> findByUserId(Long userId);

    List<PortfolioSnapshot> findByUserOrderBySnapshotTimestampDesc(User user);

}