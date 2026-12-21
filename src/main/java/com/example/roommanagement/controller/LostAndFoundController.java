package com.example.roommanagement.controller;

import com.example.roommanagement.entity.LostAndFoundEntity;
import com.example.roommanagement.enums.LostAndFoundStatus;
import com.example.roommanagement.service.LostAndFoundService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/lost-and-found")
public class LostAndFoundController {
    private final LostAndFoundService lostAndFoundService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LostAndFoundEntity createReport(@RequestBody LostAndFoundEntity report) {
        return lostAndFoundService.createReport(report);
    }

    @GetMapping("/{id}")
    public LostAndFoundEntity getReportById(@PathVariable Long id) {
        return lostAndFoundService.getReportById(id);
    }

    @GetMapping
    public List<LostAndFoundEntity> getAllReports() {
        return lostAndFoundService.getAllReports();
    }

    @PatchMapping("/{id}/status")
    public LostAndFoundEntity updateStatus(@PathVariable Long id, @RequestBody Map<String, LostAndFoundStatus> body) {
        return lostAndFoundService.updateStatus(id, body.get("status"));
    }
}
