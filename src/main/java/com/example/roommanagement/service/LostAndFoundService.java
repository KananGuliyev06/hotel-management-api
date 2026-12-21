package com.example.roommanagement.service;

import com.example.roommanagement.Exceptions.InvalidBookingInformation;
import com.example.roommanagement.Exceptions.LostAndFoundNotFoundException;
import com.example.roommanagement.entity.LostAndFoundEntity;
import com.example.roommanagement.enums.LostAndFoundStatus;
import com.example.roommanagement.repository.LostAndFoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@Service
public class LostAndFoundService {
    private final LostAndFoundRepository lostAndFoundRepository;
    private final RoomService roomService;

    public LostAndFoundEntity createReport(LostAndFoundEntity report) {
        if (report.getRoomId() == null) {
            throw new InvalidBookingInformation("Room ID is required");
        }
        roomService.getRoomById(report.getRoomId());

        if (report.getItemName() == null || report.getItemName().isBlank()) {
            throw new InvalidBookingInformation("Item name is required");
        }
        if (report.getFoundDate() == null || report.getFoundDate().isAfter(LocalDate.now())) {
            throw new InvalidBookingInformation("Found date is required and cannot be in the future");
        }

        report.setStatus(LostAndFoundStatus.FOUND);
        return lostAndFoundRepository.save(report);
    }

    public LostAndFoundEntity getReportById(Long id) {
        return lostAndFoundRepository.findById(id)
                .orElseThrow(() -> new LostAndFoundNotFoundException("Lost-and-found report with id " + id + " not found"));
    }

    public List<LostAndFoundEntity> getAllReports() {
        return lostAndFoundRepository.findAll();
    }

    @Transactional
    public LostAndFoundEntity updateStatus(Long id, LostAndFoundStatus status) {
        if (status == null) {
            throw new InvalidBookingInformation("Status is required");
        }
        LostAndFoundEntity report = getReportById(id);
        report.setStatus(status);
        return lostAndFoundRepository.save(report);
    }
}
