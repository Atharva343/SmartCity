package com.smartcity.repository;

import com.smartcity.entity.Complaint;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class ComplaintRepositoryCustomImpl implements ComplaintRepositoryCustom {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Page<Complaint> searchComplaints(String userId, String status, String category, String priority, String search, String sortStr, Pageable pageable) {
        Query query = new Query();

        if (userId != null && !userId.trim().isEmpty()) {
            query.addCriteria(Criteria.where("user").is(new ObjectId(userId)));
        }

        if (status != null && !status.trim().isEmpty()) {
            query.addCriteria(Criteria.where("status").is(status));
        }

        if (category != null && !category.trim().isEmpty()) {
            query.addCriteria(Criteria.where("category").is(category));
        }

        if (priority != null && !priority.trim().isEmpty()) {
            query.addCriteria(Criteria.where("priority").is(priority));
        }

        if (search != null && !search.trim().isEmpty()) {
            String trimmedSearch = search.trim();
            Criteria searchCriteria = new Criteria().orOperator(
                Criteria.where("title").regex(trimmedSearch, "i"),
                Criteria.where("location.address").regex(trimmedSearch, "i"),
                Criteria.where("location.pincode").regex(trimmedSearch, "i"),
                Criteria.where("location.city").regex(trimmedSearch, "i")
            );
            query.addCriteria(searchCriteria);
        }

        long total = mongoTemplate.count(query, Complaint.class);

        query.with(pageable);
        query.with(parseSort(sortStr));

        List<Complaint> content = mongoTemplate.find(query, Complaint.class);
        return new PageImpl<>(content, pageable, total);
    }

    private Sort parseSort(String sortStr) {
        if (sortStr == null || sortStr.trim().isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        String field = sortStr.trim();
        Sort.Direction direction = Sort.Direction.ASC;
        if (field.startsWith("-")) {
            direction = Sort.Direction.DESC;
            field = field.substring(1);
        }
        if (field.equals("_id") || field.equals("id")) {
            field = "id";
        }
        return Sort.by(direction, field);
    }

    @Override
    public Double getAverageResolutionHours() {
        Aggregation agg = Aggregation.newAggregation(
            Aggregation.match(Criteria.where("status").is("Resolved").and("resolvedAt").exists(true)),
            Aggregation.project()
                .and(ArithmeticOperators.Divide.valueOf(
                    ArithmeticOperators.Subtract.valueOf("resolvedAt").subtract("createdAt")
                ).divideBy(3600000.0)).as("hours"),
            Aggregation.group().avg("hours").as("avg")
        );

        AggregationResults<Map> results = mongoTemplate.aggregate(agg, "complaints", Map.class);
        List<Map> mapped = results.getMappedResults();
        if (!mapped.isEmpty() && mapped.get(0).get("avg") != null) {
            return ((Number) mapped.get(0).get("avg")).doubleValue();
        }
        return null;
    }

    @Override
    public List<Map> getCategoryStats() {
        Aggregation agg = Aggregation.newAggregation(
            Aggregation.group("category")
                .count().as("count")
                .sum(ConditionalOperators.when(Criteria.where("status").is("Resolved")).then(1).otherwise(0)).as("resolved"),
            Aggregation.sort(Sort.Direction.DESC, "count")
        );

        AggregationResults<Map> results = mongoTemplate.aggregate(agg, "complaints", Map.class);
        return results.getMappedResults();
    }

    @Override
    public List<Map> getMonthlyTrend() {
        Aggregation agg = Aggregation.newAggregation(
            Aggregation.project()
                .and(DateOperators.dateOf("createdAt").year()).as("year")
                .and(DateOperators.dateOf("createdAt").month()).as("month")
                .and("status").as("status"),
            Aggregation.group("year", "month")
                .count().as("total")
                .sum(ConditionalOperators.when(Criteria.where("status").is("Resolved")).then(1).otherwise(0)).as("resolved")
                .sum(ConditionalOperators.when(Criteria.where("status").is("Pending")).then(1).otherwise(0)).as("pending"),
            Aggregation.sort(Sort.by(Sort.Order.asc("year"), Sort.Order.asc("month"))),
            Aggregation.limit(7)
        );

        AggregationResults<Map> results = mongoTemplate.aggregate(agg, "complaints", Map.class);
        return results.getMappedResults();
    }

    @Override
    public List<Map> getPriorityStats() {
        Aggregation agg = Aggregation.newAggregation(
            Aggregation.group("priority").count().as("count"),
            Aggregation.sort(Sort.Direction.DESC, "count")
        );

        AggregationResults<Map> results = mongoTemplate.aggregate(agg, "complaints", Map.class);
        return results.getMappedResults();
    }
}
