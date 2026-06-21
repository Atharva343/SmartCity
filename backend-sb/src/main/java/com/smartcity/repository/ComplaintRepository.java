package com.smartcity.repository;

import com.smartcity.entity.Complaint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends MongoRepository<Complaint, String>, ComplaintRepositoryCustom {

    List<Complaint> findByPriorityInAndStatus(List<String> priorities, String status, Pageable pageable);

    @Query(value = "{}", fields = "{ 'location': 1, 'category': 1, 'status': 1, 'priority': 1 }")
    List<Complaint> findAllHeatmapPoints();

    long countByStatus(String status);

    long countByCreatedAtGreaterThanEqual(java.time.Instant date);
}
