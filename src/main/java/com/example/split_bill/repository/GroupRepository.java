package com.example.split_bill.repository;

import com.example.split_bill.model.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Long> {

    boolean existsByName(String name);

    @Query("SELECT DISTINCT g FROM Group g LEFT JOIN FETCH g.participants WHERE g.id = :id")
    Optional<Group> findByIdWithParticipants(@Param("id") Long id);

    @Query("SELECT DISTINCT g FROM Group g LEFT JOIN FETCH g.participants")
    List<Group> findAllWithParticipants();
}
