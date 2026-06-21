package com.smartcity.service;

import com.smartcity.dto.*;
import com.smartcity.entity.Complaint;
import com.smartcity.entity.User;
import com.smartcity.exception.ApiException;
import com.smartcity.repository.ComplaintRepository;
import com.smartcity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private UserService userService;

    public ComplaintDto createComplaint(String userId, String title, String description, String category,
                                        String priority, String address, String landmark, String pincode,
                                        String city, String district, String state, Double latitude, Double longitude,
                                        MultipartFile[] images) {
        // Validations
        if (latitude == null || longitude == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Location coordinates are required. Use GPS or enter a pincode.");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Address is required");
        }
        if (pincode != null && !pincode.trim().isEmpty() && !pincode.trim().matches("^\\d{6}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Pincode must be exactly 6 digits");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        // Upload images to Cloudinary
        List<Complaint.ComplaintImage> uploadedImages = new ArrayList<>();
        if (images != null) {
            for (MultipartFile file : images) {
                if (file != null && !file.isEmpty()) {
                    try {
                        Map uploadResult = cloudinaryService.uploadImage(file);
                        String url = String.valueOf(uploadResult.get("secure_url"));
                        String publicId = String.valueOf(uploadResult.get("public_id"));
                        uploadedImages.add(new Complaint.ComplaintImage(url, publicId));
                    } catch (IOException e) {
                        // Suppress or handle
                    }
                }
            }
        }

        Complaint.Location loc = Complaint.Location.builder()
                .type("Point")
                .coordinates(new double[]{longitude, latitude}) // [longitude, latitude]
                .address(address.trim())
                .landmark(landmark != null ? landmark.trim() : "")
                .pincode(pincode != null ? pincode.trim() : "")
                .city(city != null ? city.trim() : "")
                .district(district != null ? district.trim() : "")
                .state(state != null ? state.trim() : "")
                .build();

        Complaint.StatusHistoryItem historyItem = Complaint.StatusHistoryItem.builder()
                .status("Pending")
                .updatedBy(user)
                .comment("Complaint submitted by citizen")
                .timestamp(Instant.now())
                .build();

        Complaint complaint = Complaint.builder()
                .title(title.trim())
                .description(description.trim())
                .category(category)
                .priority(priority != null ? priority : "Medium")
                .images(uploadedImages)
                .location(loc)
                .user(user)
                .statusHistory(Collections.singletonList(historyItem))
                .status("Pending")
                .viewCount(0)
                .build();

        complaintRepository.save(complaint);

        return mapToDto(complaint, "detail");
    }

    public Page<ComplaintDto> getMyComplaints(String userId, String status, String category, String search, String sort, int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<Complaint> complaintsPage = complaintRepository.searchComplaints(userId, status, category, null, search, sort, pageable);
        return complaintsPage.map(c -> mapToDto(c, "citizen_list"));
    }

    public Page<ComplaintDto> getAllComplaints(String status, String category, String priority, String search, String sort, int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<Complaint> complaintsPage = complaintRepository.searchComplaints(null, status, category, priority, search, sort, pageable);
        return complaintsPage.map(c -> mapToDto(c, "admin_list"));
    }

    public ComplaintDto getComplaint(String userId, String userRole, String complaintId) {
        Complaint c = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Complaint not found"));

        if (!c.getUser().getId().equals(userId) && !userRole.equals("admin")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied");
        }

        c.setViewCount(c.getViewCount() + 1);
        complaintRepository.save(c);

        return mapToDto(c, "detail");
    }

    public void deleteComplaint(String userId, String userRole, String complaintId) {
        Complaint c = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));

        if (!c.getUser().getId().equals(userId) && !userRole.equals("admin")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied");
        }

        // Delete from Cloudinary
        for (Complaint.ComplaintImage img : c.getImages()) {
            if (img.getPublicId() != null) {
                try {
                    cloudinaryService.deleteImage(img.getPublicId());
                } catch (IOException e) {
                    // Suppress
                }
            }
        }

        complaintRepository.delete(c);
    }

    public UpvoteResponse upvoteComplaint(String userId, String complaintId) {
        Complaint c = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));

        int index = c.getUpvotes().indexOf(userId);
        boolean upvoted;
        if (index > -1) {
            c.getUpvotes().remove(index);
            upvoted = false;
        } else {
            c.getUpvotes().add(userId);
            upvoted = true;
        }

        complaintRepository.save(c);

        return UpvoteResponse.builder()
                .success(true)
                .upvotes(c.getUpvotes().size())
                .upvoted(upvoted)
                .build();
    }

    public List<HeatmapPointDto> getHeatmap() {
        List<Complaint> complaints = complaintRepository.findAllHeatmapPoints();
        return complaints.stream().map(c -> {
            double[] coords = c.getLocation().getCoordinates();
            double intensity = switch (c.getPriority()) {
                case "Critical" -> 1.0;
                case "High" -> 0.75;
                case "Medium" -> 0.5;
                case "Low" -> 0.25;
                default -> 0.5;
            };
            return HeatmapPointDto.builder()
                    .lng(coords[0])
                    .lat(coords[1])
                    .category(c.getCategory())
                    .status(c.getStatus())
                    .priority(c.getPriority())
                    .intensity(intensity)
                    .build();
        }).collect(Collectors.toList());
    }

    public List<ComplaintDto> getAlerts() {
        Pageable pageable = PageRequest.of(0, 15);
        List<Complaint> alerts = complaintRepository.findByPriorityInAndStatus(Arrays.asList("Critical", "High"), "Pending", pageable);
        return alerts.stream().map(c -> mapToDto(c, "recent_complaints")).collect(Collectors.toList());
    }

    public ComplaintDto updateStatus(String adminId, String complaintId, StatusUpdateRequest req) {
        String status = req.getStatus();
        String comment = req.getComment();
        String priority = req.getPriority();

        List<String> validStatuses = Arrays.asList("Pending", "In Progress", "Resolved", "Rejected");
        if (status == null || !validStatuses.contains(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be one of: " + String.join(", ", validStatuses));
        }

        if (comment == null || comment.trim().length() < 5) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please provide a comment (min 5 characters) explaining the status update");
        }

        Complaint c = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Complaint not found"));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Admin user not found"));

        c.setStatus(status);
        c.setAdminComment(comment.trim());
        if (priority != null && !priority.trim().isEmpty()) {
            c.setPriority(priority.trim());
        }
        if ("Resolved".equals(status)) {
            c.setResolvedAt(Instant.now());
        }

        Complaint.StatusHistoryItem historyItem = Complaint.StatusHistoryItem.builder()
                .status(status)
                .updatedBy(admin)
                .comment(comment.trim())
                .timestamp(Instant.now())
                .build();

        c.getStatusHistory().add(historyItem);
        complaintRepository.save(c);

        return mapToDto(c, "detail");
    }

    public DashboardStatsDto getDashboardStats() {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        Instant startOfMonth = now.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS).toInstant();
        Instant startOfWeek = now.minusDays(7).truncatedTo(ChronoUnit.DAYS).toInstant();
        Instant startOfToday = now.truncatedTo(ChronoUnit.DAYS).toInstant();

        long total = complaintRepository.count();
        long pending = complaintRepository.countByStatus("Pending");
        long inProgress = complaintRepository.countByStatus("In Progress");
        long resolved = complaintRepository.countByStatus("Resolved");
        long rejected = complaintRepository.countByStatus("Rejected");

        long totalUsers = userRepository.countByRole("user");
        long totalAdmins = userRepository.countByRole("admin");

        long thisMonth = complaintRepository.countByCreatedAtGreaterThanEqual(startOfMonth);
        long thisWeek = complaintRepository.countByCreatedAtGreaterThanEqual(startOfWeek);
        long today = complaintRepository.countByCreatedAtGreaterThanEqual(startOfToday);

        double resolutionRate = total > 0 ? Math.round(((double) resolved / total) * 100.0) : 0.0;

        Double avgResolutionHours = complaintRepository.getAverageResolutionHours();
        if (avgResolutionHours != null) {
            avgResolutionHours = Math.round(avgResolutionHours * 10.0) / 10.0;
        }

        List<Map> categoryStats = complaintRepository.getCategoryStats();
        List<Map> rawMonthly = complaintRepository.getMonthlyTrend();
        List<Map> priorityStats = complaintRepository.getPriorityStats();

        // Convert monthly trend months to strings
        String[] MONTH_NAMES = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        List<Map> formattedMonthly = new ArrayList<>();
        for (Map m : rawMonthly) {
            Map<String, Object> innerId = (Map<String, Object>) m.get("_id");
            if (innerId != null) {
                int monthNum = ((Number) innerId.get("month")).intValue();
                int yearNum = ((Number) innerId.get("year")).intValue();
                String monthStr = MONTH_NAMES[monthNum - 1] + " '" + String.valueOf(yearNum).substring(2);

                Map<String, Object> formattedMap = new HashMap<>();
                formattedMap.put("month", monthStr);
                formattedMap.put("total", m.get("total"));
                formattedMap.put("resolved", m.get("resolved"));
                formattedMap.put("pending", m.get("pending"));
                formattedMonthly.add(formattedMap);
            }
        }

        // Recent 8 complaints populated user with name and phone
        Pageable pageable = PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Complaint> recent = complaintRepository.findAll(pageable).getContent();
        List<ComplaintDto> recentDtos = recent.stream()
                .map(c -> mapToDto(c, "recent_complaints"))
                .collect(Collectors.toList());

        return DashboardStatsDto.builder()
                .total(total)
                .pending(pending)
                .inProgress(inProgress)
                .resolved(resolved)
                .rejected(rejected)
                .totalUsers(totalUsers)
                .totalAdmins(totalAdmins)
                .thisMonth(thisMonth)
                .thisWeek(thisWeek)
                .today(today)
                .resolutionRate(resolutionRate)
                .avgResolutionHours(avgResolutionHours)
                .categoryStats(categoryStats)
                .monthlyTrend(formattedMonthly)
                .priorityStats(priorityStats)
                .recentComplaints(recentDtos)
                .build();
    }

    public Page<UserDto> getUsers(String search, int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<User> usersPage;
        if (search != null && !search.trim().isEmpty()) {
            usersPage = userRepository.findByRoleAndSearch("user", search.trim(), pageable);
        } else {
            usersPage = userRepository.findByRole("user", pageable);
        }
        return usersPage.map(userService::mapToUserDto);
    }

    public UserDto toggleUserStatus(String adminId, String userId) {
        if (adminId.equals(userId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot deactivate your own account");
        }

        User u = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        u.setActive(!u.isActive());
        userRepository.save(u);

        return userService.mapToUserDto(u);
    }

    private ComplaintDto mapToDto(Complaint c, String projection) {
        if (c == null) return null;

        UserDto userDto = null;
        if (c.getUser() != null) {
            User u = c.getUser();
            if ("citizen_list".equals(projection)) {
                userDto = UserDto.builder().id(u.getId()).name(u.getName()).build();
            } else if ("recent_complaints".equals(projection)) {
                userDto = UserDto.builder().id(u.getId()).name(u.getName()).phone(u.getPhone()).build();
            } else {
                userDto = UserDto.builder().id(u.getId()).name(u.getName()).email(u.getEmail()).phone(u.getPhone()).build();
            }
        }

        UserDto assignedDto = null;
        if (c.getAssignedTo() != null && "admin_list".equals(projection)) {
            User a = c.getAssignedTo();
            assignedDto = UserDto.builder().id(a.getId()).name(a.getName()).department(a.getDepartment()).build();
        }

        List<ComplaintDto.ComplaintImageDto> imageDtos = null;
        if (c.getImages() != null && !"recent_complaints".equals(projection)) {
            imageDtos = c.getImages().stream().map(img -> ComplaintDto.ComplaintImageDto.builder()
                    .url(img.getUrl())
                    .publicId(img.getPublicId())
                    .build()).collect(Collectors.toList());
        }

        ComplaintDto.LocationDto locationDto = null;
        if (c.getLocation() != null) {
            Complaint.Location loc = c.getLocation();
            if ("recent_complaints".equals(projection)) {
                locationDto = ComplaintDto.LocationDto.builder()
                        .city(loc.getCity())
                        .pincode(loc.getPincode())
                        .build();
            } else {
                locationDto = ComplaintDto.LocationDto.builder()
                        .type(loc.getType())
                        .coordinates(loc.getCoordinates())
                        .address(loc.getAddress())
                        .landmark(loc.getLandmark())
                        .pincode(loc.getPincode())
                        .city(loc.getCity())
                        .district(loc.getDistrict())
                        .state(loc.getState())
                        .build();
            }
        }

        List<ComplaintDto.StatusHistoryDto> historyDtos = null;
        if (c.getStatusHistory() != null && !"recent_complaints".equals(projection)) {
            historyDtos = c.getStatusHistory().stream().map(h -> {
                UserDto updatedByDto = null;
                if (h.getUpdatedBy() != null) {
                    User ub = h.getUpdatedBy();
                    updatedByDto = UserDto.builder()
                            .id(ub.getId())
                            .name(ub.getName())
                            .role(ub.getRole())
                            .department(ub.getDepartment())
                            .build();
                }
                return ComplaintDto.StatusHistoryDto.builder()
                        .status(h.getStatus())
                        .updatedBy(updatedByDto)
                        .comment(h.getComment())
                        .timestamp(h.getTimestamp())
                        .build();
            }).collect(Collectors.toList());
        }

        if ("recent_complaints".equals(projection)) {
            return ComplaintDto.builder()
                    .id(c.getId())
                    .title(c.getTitle())
                    .status(c.getStatus())
                    .priority(c.getPriority())
                    .category(c.getCategory())
                    .location(locationDto)
                    .createdAt(c.getCreatedAt())
                    .user(userDto)
                    .build();
        }

        return ComplaintDto.builder()
                .id(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory())
                .status(c.getStatus())
                .priority(c.getPriority())
                .images(imageDtos)
                .location(locationDto)
                .user(userDto)
                .assignedTo(assignedDto)
                .statusHistory(historyDtos)
                .adminComment(c.getAdminComment())
                .upvotes(c.getUpvotes())
                .viewCount(c.getViewCount())
                .resolvedAt(c.getResolvedAt())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
