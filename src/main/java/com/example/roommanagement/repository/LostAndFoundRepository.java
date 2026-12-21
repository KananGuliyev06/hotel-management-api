package com.example.roommanagement.repository;

import com.example.roommanagement.entity.LostAndFoundEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LostAndFoundRepository extends JpaRepository<LostAndFoundEntity, Long> {
}
