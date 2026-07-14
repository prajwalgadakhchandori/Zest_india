package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Employee;
import com.example.demo.model.LoginDto;
import com.example.demo.model.LoginRequest;
import com.example.demo.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/rest")
@Tag(name = "Employee API", description = "Employee Management REST APIs")
public class EmployeeController {
	private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

	@Autowired
	EmployeeService employeeService;

	@Operation(summary = "Create Employee", description = "Creates a new employee if the email is unique.")
	@PostMapping("/employee")
	public ResponseEntity<Employee> saveEmployee(@RequestBody Employee emp) {

		Employee savedEmployee = employeeService.saveEmployee(emp);

		return ResponseEntity.status(HttpStatus.CREATED).body(savedEmployee);
	}

	@Operation(summary = "Login Employee", description = "Login using email and password")
	@PostMapping("/login")
	public ResponseEntity<LoginDto> login(@RequestBody LoginRequest request) {

		LoginDto response = employeeService.login(request);

		return ResponseEntity.ok(response);
	}

	@Operation(summary = "Get Employee List", description = "Returns the paginated list of all employees. Requires a valid JWT token.")
	@GetMapping("/employees")
	public ResponseEntity<Page<Employee>> getEmployeeList(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		log.info("enter in the get Employee");

		Pageable pageable = sortDir.equalsIgnoreCase("asc") ? PageRequest.of(page, size, Sort.by(sortBy).ascending())
				: PageRequest.of(page, size, Sort.by(sortBy).descending());

		Page<Employee> employees = employeeService.getEmployeeList(pageable);

		return ResponseEntity.ok(employees);
	}

	@Operation(summary = "Update Employee", description = "Updates the details of an existing employee. Requires a valid JWT token.")
	@PatchMapping("/employee/{id}")
	public ResponseEntity<Employee> updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {

		Employee updatedEmployee = employeeService.updateEmployee(id, employee);

		return ResponseEntity.ok(updatedEmployee);
	}

	@Operation(summary = "Delete Employee", description = "Delete an existing employee. Requires a valid JWT token.")
	@DeleteMapping("/employee/{id}")
	public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {

		employeeService.deleteEmployeeById(id);

		return ResponseEntity.ok(Map.of("status", "success", "message", "Employee deleted successfully", "timestamp",
				LocalDateTime.now()));
	}

}
