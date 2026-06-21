package com.smartcity.repository;

import com.smartcity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    @Query("{ 'phone': { $regex: ?0 } }")
    Optional<User> findByPhoneRegex(String phoneRegex);

    long countByRole(String role);

    Page<User> findByRole(String role, Pageable pageable);

    @Query("{ 'role': ?0, '$or': [ { 'name': { $regex: ?1, $options: 'i' } }, { 'email': { $regex: ?1, $options: 'i' } }, { 'phone': { $regex: ?1, $options: 'i' } } ] }")
    Page<User> findByRoleAndSearch(String role, String search, Pageable pageable);
}
