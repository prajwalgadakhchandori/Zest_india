package com.example.demo.repo;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class EmployeeRepositaryTest {
	@Autowired
    private EmployeeRepositary employeeRepo;

    @Test
    void testExistsByEmail() {

        boolean exists = employeeRepo.existsByEmail("prajwal@gmail.com");

        assertTrue(exists);
    }
}
