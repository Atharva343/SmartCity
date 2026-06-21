package com.smartcity.repository;

import com.smartcity.entity.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface ComplaintRepositoryCustom {

    Page<Complaint> searchComplaints(String userId, String status, String category, String priority, String search, String sortStr, Pageable pageable);

    Double getAverageResolutionHours();

    List<Map> getCategoryStats();

    List<Map> getMonthlyTrend();

    List<Map> getPriorityStats();
}
