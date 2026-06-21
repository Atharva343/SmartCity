package com.smartcity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long total;
    private long pending;
    private long inProgress;
    private long resolved;
    private long rejected;
    private long totalUsers;
    private long totalAdmins;
    private long thisMonth;
    private long thisWeek;
    private long today;
    private double resolutionRate;
    private Double avgResolutionHours;
    private List<Map> categoryStats;
    private List<Map> monthlyTrend;
    private List<Map> priorityStats;
    private List<ComplaintDto> recentComplaints;
}
