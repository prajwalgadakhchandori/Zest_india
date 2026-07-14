package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.configuration.JwtUtil;
import com.example.demo.exception.DuplicateEmailException;
import com.example.demo.model.Employee;
import com.example.demo.model.LoginDto;
import com.example.demo.model.LoginRequest;
import com.example.demo.repo.EmployeeRepositary;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

	@Mock
	private EmployeeRepositary employeeRepo;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtUtil jwtUtil;

	@InjectMocks
	private EmployeeService employeeService;

	private Employee employee;

	@BeforeEach
	void setUp() {
		Date date = new Date();
		employee = new Employee();

		employee.setId(1L);
		employee.setName("John");
		employee.setEmail("john@gmail.com");
		employee.setPassword("123456");
		employee.setDepartment("IT");
		employee.setPosition("Developer");
		employee.setSalary(50000.0);
		employee.setDateOfJoining(date);
	}

	@Test
	void saveEmployee_ShouldSaveEmployeeSuccessfully() {

		when(employeeRepo.existsByEmail(employee.getEmail())).thenReturn(false);

		when(passwordEncoder.encode("123456")).thenReturn("encodedPassword");

		when(employeeRepo.save(any(Employee.class))).thenReturn(employee);

		Employee saved = employeeService.saveEmployee(employee);

		assertNotNull(saved);
		assertEquals("John", saved.getName());

		verify(employeeRepo, times(1)).save(any(Employee.class));
	}

	@Test
	void saveEmployee_ShouldThrowDuplicateEmailException() {

		when(employeeRepo.existsByEmail(employee.getEmail())).thenReturn(true);

		assertThrows(DuplicateEmailException.class, () -> employeeService.saveEmployee(employee));
	}

	@Test
	void login_ShouldReturnJwtToken() {

		LoginRequest request = new LoginRequest();
		request.setEmail("prajwal321@gmail.com");
		request.setPassword("prajwal");

		employee.setEmail("prajwal321@gmail.com");
		employee.setPassword("$2a$10$6XDNGf6jgjGCXUHfZ2OGpOfGutlig9Cc5ZcwoV7/wNGQVmiNrGmIS");

		when(employeeRepo.findByEmail(request.getEmail())).thenReturn(Optional.of(employee));

		when(passwordEncoder.matches(request.getPassword(), employee.getPassword())).thenReturn(true);

		when(jwtUtil.generateToken(employee.getEmail())).thenReturn("jwt-token");

		LoginDto dto = employeeService.login(request);

		assertNotNull(dto);
		assertEquals("jwt-token", dto.getJwt());
		assertEquals(employee.getEmail(), dto.getEmail());

		verify(employeeRepo).findByEmail(request.getEmail());
		verify(passwordEncoder).matches(request.getPassword(), employee.getPassword());
		verify(jwtUtil).generateToken(employee.getEmail());
	}

	@Test
	void deleteEmployee_ShouldDeleteEmployee() {

		when(employeeRepo.findById(1L)).thenReturn(Optional.of(employee));

		employeeService.deleteEmployeeById(1L);

		verify(employeeRepo).delete(employee);
	}

}
