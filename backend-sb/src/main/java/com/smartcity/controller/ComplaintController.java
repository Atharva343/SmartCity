package com.smartcity.controller;

import com.smartcity.dto.ComplaintDto;
import com.smartcity.dto.HeatmapPointDto;
import com.smartcity.dto.PaginationDto;
import com.smartcity.dto.UpvoteResponse;
import com.smartcity.security.UserPrincipal;
import com.smartcity.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @GetMapping("/heatmap")
    public ResponseEntity<Map<String, Object>> getHeatmap() {
        List<HeatmapPointDto> points = complaintService.getHeatmap();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("points", points);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMyComplaints(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "sort", defaultValue = "-createdAt") String sort,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {

        Page<ComplaintDto> pageResult = complaintService.getMyComplaints(
                principal.getId(), status, category, search, sort, page, limit);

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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> createComplaint(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam(value = "priority", required = false) String priority,
            @RequestParam("address") String address,
            @RequestParam(value = "landmark", required = false) String landmark,
            @RequestParam(value = "pincode", required = false) String pincode,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "district", required = false) String district,
            @RequestParam(value = "state", required = false) String state,
            @RequestParam("latitude") Double latitude,
            @RequestParam("longitude") Double longitude,
            @RequestParam(value = "images", required = false) MultipartFile[] images) {

        ComplaintDto complaint = complaintService.createComplaint(
                principal.getId(), title, description, category, priority, address,
                landmark, pincode, city, district, state, latitude, longitude, images);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("complaint", complaint);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getComplaint(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") String id) {
        ComplaintDto complaint = complaintService.getComplaint(principal.getId(), principal.getUser().getRole(), id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("complaint", complaint);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteComplaint(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") String id) {
        complaintService.deleteComplaint(principal.getId(), principal.getUser().getRole(), id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Complaint deleted");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/upvote")
    public ResponseEntity<UpvoteResponse> upvoteComplaint(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") String id) {
        UpvoteResponse response = complaintService.upvoteComplaint(principal.getId(), id);
        return ResponseEntity.ok(response);
    }
}
