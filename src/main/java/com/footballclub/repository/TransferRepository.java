package com.footballclub.repository;

import com.footballclub.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    List<Transfer> findAllByOrderByTransferDateDescIdDesc();

    List<Transfer> findTop5ByOrderByTransferDateDescIdDesc();

    List<Transfer> findByPlayerIdOrderByTransferDateDesc(Long playerId);

    @Query("SELECT COUNT(t) FROM Transfer t WHERE t.fromTeam.id = :teamId OR t.toTeam.id = :teamId")
    long countByTeam(@Param("teamId") Long teamId);

    @Query("SELECT COALESCE(SUM(t.fee), 0) FROM Transfer t")
    BigDecimal sumFees();
}
