package com.oudhtrade.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.oudhtrade.admin.entity.Checklist;
import com.oudhtrade.admin.enums.ChecklistStatus;
import com.oudhtrade.admin.repository.ChecklistRepository;
import com.oudhtrade.admin.repository.HistoryRepository;
import com.oudhtrade.admin.service.ChecklistService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class MySqlChecklistFlowIntegrationTest {
    private static final UUID WAITING_CHECKLIST =
            UUID.fromString("70000000-0000-0000-0000-000000000005");

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @Autowired private ChecklistRepository checklistRepository;
    @Autowired private HistoryRepository historyRepository;
    @Autowired private ChecklistService checklistService;

    @Test
    void flywaySeedsRowsAndApprovalPublishesDraft() {
        assertEquals(7, checklistRepository.count());
        ChecklistResponseAssert.assertPublished(
                checklistService.approve(WAITING_CHECKLIST));

        Checklist approved = checklistRepository.findById(WAITING_CHECKLIST).orElseThrow();
        assertEquals(ChecklistStatus.PUBLISHED, approved.getStatus());
        assertTrue(approved.getLastPublished() != null);
        assertTrue(approved.getDocuments().stream().anyMatch(document -> document.getName().equals("VAT certificate")));
        assertTrue(approved.getDraftDocuments().isEmpty());
        assertEquals(1, historyRepository.count());
        assertEquals("System", historyRepository.findAllByOrderByOccurredAtDesc().get(0).getActor());
    }

    private static final class ChecklistResponseAssert {
        private ChecklistResponseAssert() {
        }

        static void assertPublished(com.oudhtrade.admin.dto.response.ChecklistResponse response) {
            assertEquals("published", response.status());
            assertTrue(response.statusLabel().startsWith("Published v"));
        }
    }
}
