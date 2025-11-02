package com.oreo.insight.repo;

import com.oreo.insight.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface SalesRepository extends JpaRepository<Sale, Long> {

    @Query("select s from Sale s where (:branch is null or s.branch = :branch) and s.soldAt between :from and :to")
    List<Sale> findByDateRangeAndBranch(@Param("from") Instant from, @Param("to") Instant to, @Param("branch") String branch);

    @Query("select s from Sale s where s.soldAt between :from and :to")
    List<Sale> findByDateRange(@Param("from") Instant from, @Param("to") Instant to);
}
