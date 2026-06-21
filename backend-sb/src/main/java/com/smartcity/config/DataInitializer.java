package com.smartcity.config;

import com.smartcity.entity.User;
import com.smartcity.entity.Complaint;
import com.smartcity.repository.UserRepository;
import com.smartcity.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
        seedComplaints();
    }

    private void seedUsers() {
        // Seed ravi@gmail.com (Citizen)
        if (userRepository.findByEmail("ravi@gmail.com").isEmpty()) {
            User citizen1 = User.builder()
                    .name("Ravi Kumar")
                    .email("ravi@gmail.com")
                    .phone("9876543210")
                    .password(passwordEncoder.encode("Citizen@123"))
                    .role("user")
                    .isActive(true)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            userRepository.save(citizen1);
        }

        // Seed anitha@gmail.com (Citizen 2)
        if (userRepository.findByEmail("anitha@gmail.com").isEmpty()) {
            User citizen2 = User.builder()
                    .name("Anitha Sen")
                    .email("anitha@gmail.com")
                    .phone("9876543220")
                    .password(passwordEncoder.encode("Citizen@123"))
                    .role("user")
                    .isActive(true)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            userRepository.save(citizen2);
        }

        // Seed admin@smartcity.gov.in (Admin)
        if (userRepository.findByEmail("admin@smartcity.gov.in").isEmpty()) {
            User admin1 = User.builder()
                    .name("System Admin")
                    .email("admin@smartcity.gov.in")
                    .phone("9876543211")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role("admin")
                    .department("IT Department")
                    .employeeId("EMP001")
                    .isActive(true)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            userRepository.save(admin1);
        }

        // Seed priya.admin@smartcity.gov.in (Admin 2)
        if (userRepository.findByEmail("priya.admin@smartcity.gov.in").isEmpty()) {
            User admin2 = User.builder()
                    .name("Priya Sharma")
                    .email("priya.admin@smartcity.gov.in")
                    .phone("9876543221")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role("admin")
                    .department("Health & Sanitation")
                    .employeeId("EMP002")
                    .isActive(true)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            userRepository.save(admin2);
        }
    }

    private void seedComplaints() {
        if (complaintRepository.count() == 0) {
            User citizen1 = userRepository.findByEmail("ravi@gmail.com").orElse(null);
            User citizen2 = userRepository.findByEmail("anitha@gmail.com").orElse(null);
            User admin1 = userRepository.findByEmail("admin@smartcity.gov.in").orElse(null);

            if (citizen1 == null) return;

            // Complaint 1: Pothole in Indiranagar
            Complaint.Location loc1 = Complaint.Location.builder()
                    .type("Point")
                    .coordinates(new double[]{77.6412, 12.9719}) // [longitude, latitude]
                    .address("100 Feet Road, Indiranagar, Bengaluru, Karnataka")
                    .landmark("Near Metro Station")
                    .pincode("560038")
                    .city("Bengaluru")
                    .district("Bengaluru Urban")
                    .state("Karnataka")
                    .build();

            Complaint c1 = Complaint.builder()
                    .title("Huge Pothole on 100 Feet Road")
                    .description("There is a large pothole right in front of the Indiranagar Metro Station. It is causing major traffic bottlenecks and is a severe hazard for two-wheelers, especially at night.")
                    .category("Roads & Traffic")
                    .status("Pending")
                    .priority("High")
                    .location(loc1)
                    .user(citizen1)
                    .createdAt(Instant.now().minusSeconds(86400 * 2)) // 2 days ago
                    .updatedAt(Instant.now().minusSeconds(86400 * 2))
                    .build();

            // Complaint 2: Garbage heap in Koramangala
            Complaint.Location loc2 = Complaint.Location.builder()
                    .type("Point")
                    .coordinates(new double[]{77.6245, 12.9348})
                    .address("80 Feet Rd, 4th Block, Koramangala, Bengaluru, Karnataka")
                    .landmark("Opposite Maharaja Restaurant")
                    .pincode("560034")
                    .city("Bengaluru")
                    .district("Bengaluru Urban")
                    .state("Karnataka")
                    .build();

            Complaint c2 = Complaint.builder()
                    .title("Unattended Garbage Overflow")
                    .description("A large heap of municipal garbage has been accumulating for the last 4 days. It is producing an unbearable stench and attracting stray animals.")
                    .category("Garbage & Waste")
                    .status("In Progress")
                    .priority("Medium")
                    .location(loc2)
                    .user(citizen2 != null ? citizen2 : citizen1)
                    .assignedTo(admin1)
                    .createdAt(Instant.now().minusSeconds(86400 * 5)) // 5 days ago
                    .updatedAt(Instant.now().minusSeconds(86400 * 3))
                    .build();

            // Complaint 3: Streetlight not working in HSR Layout
            Complaint.Location loc3 = Complaint.Location.builder()
                    .type("Point")
                    .coordinates(new double[]{77.6385, 12.9105})
                    .address("19th Main Rd, Sector 3, HSR Layout, Bengaluru, Karnataka")
                    .landmark("Near Sector 3 Park")
                    .pincode("560102")
                    .city("Bengaluru")
                    .district("Bengaluru Urban")
                    .state("Karnataka")
                    .build();

            Complaint c3 = Complaint.builder()
                    .title("Broken Streetlights on 19th Main")
                    .description("Entire row of streetlights on 19th Main Road, Sector 3 HSR Layout is not functioning since last week. The street is pitch dark and unsafe for walkers.")
                    .category("Streetlights & Electricity")
                    .status("Resolved")
                    .priority("Critical")
                    .location(loc3)
                    .user(citizen1)
                    .assignedTo(admin1)
                    .resolvedAt(Instant.now().minusSeconds(86400))
                    .createdAt(Instant.now().minusSeconds(86400 * 8)) // 8 days ago
                    .updatedAt(Instant.now().minusSeconds(86400))
                    .adminComment("Streetlight bulbs replaced and wiring issue resolved by area electrician.")
                    .build();

            complaintRepository.saveAll(Arrays.asList(c1, c2, c3));
        }
    }
}
