package com.smartcity.controller;

import com.smartcity.dto.*;
import com.smartcity.security.UserPrincipal;
import com.smartcity.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ComplaintService complaintService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        DashboardStatsDto stats = complaintService.getDashboardStats();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("stats", stats);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Object>> getAlerts() {
        List<ComplaintDto> alerts = complaintService.getAlerts();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("alerts", alerts);
        response.put("count", alerts.size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/complaints")
    public ResponseEntity<Map<String, Object>> getAllComplaints(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "priority", required = false) String priority,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "sort", defaultValue = "-createdAt") String sort,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "15") int limit) {

        Page<ComplaintDto> pageResult = complaintService.getAllComplaints(
                status, category, priority, search, sort, page, limit);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("complaints", pageResult.getContent());
        response.put("pagination", PaginationDto.builder()
                .total(pageResult.getTotalElements())
                .page(page)
                .pages(pageResult.getTotalPages())
                .build());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/complaints/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") String id,
            @RequestBody StatusUpdateRequest request) {

        ComplaintDto updated = complaintService.updateStatus(principal.getId(), id, request);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("complaint", updated);
        response.put("message", "Complaint " + request.getStatus().toLowerCase() + " successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUsers(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "20") int limit) {

        Page<UserDto> pageResult = complaintService.getUsers(search, page, limit);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("users", pageResult.getContent());
        response.put("pagination", PaginationDto.builder()
                .total(pageResult.getTotalElements())
                .page(page)
                .pages(pageResult.getTotalPages())
                .build());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") String id) {

        UserDto toggled = complaintService.toggleUserStatus(principal.getId(), id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("user", toggled);
        response.put("message", "User " + (toggled.getIsActive() ? "activated" : "deactivated") + " successfully");

        return ResponseEntity.ok(response);
    }
}
