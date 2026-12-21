package com.example.roommanagement.entity;

import com.example.roommanagement.enums.LostAndFoundStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "lost_and_found")
@Data
public class LostAndFoundEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long roomId;
    private String itemName;
    private String description;
    private LocalDate foundDate;
    private String foundBy;

    @Enumerated(EnumType.STRING)
    private LostAndFoundStatus status = LostAndFoundStatus.FOUND;
}
