package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.configuration.JwtUtil;
import com.example.demo.exception.DuplicateEmailException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Employee;
import com.example.demo.model.LoginDto;
import com.example.demo.model.LoginRequest;
import com.example.demo.repo.EmployeeRepositary;

@Service
public class EmployeeService {

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private EmployeeRepositary employeeRepo;

	@Autowired
	private JwtUtil jwtUtil;

	public Employee saveEmployee(Employee emp) {

		if (employeeRepo.existsByEmail(emp.getEmail())) {
			throw new DuplicateEmailException("Employee with email " + emp.getEmail() + " already exists.");
		}
		emp.setPassword(passwordEncoder.encode(emp.getPassword()));

		return employeeRepo.save(emp);
	}

	public LoginDto login(LoginRequest request) {

		Employee employee = employeeRepo.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("Invalid Email or Password"));

		if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {

			throw new RuntimeException("Invalid Email or Password");
		}

		String token = jwtUtil.generateToken(employee.getEmail());

		LoginDto dto = new LoginDto();
		dto.setName(employee.getName());
		dto.setEmail(employee.getEmail());
		dto.setDepartment(employee.getDepartment());
		dto.setPosition(employee.getPosition());
		dto.setSalary(employee.getSalary());
		dto.setDateOfJoining(employee.getDateOfJoining());
		dto.setJwt(token);

		return dto;
	}

	public List<Employee> getEmployeeList() {

		return employeeRepo.findAll();
	}

	public Employee updateEmployee(Long id, Employee employee) {

		Employee existingEmployee = employeeRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Employee not found"));
		if (employee.getName() != null) {
			existingEmployee.setName(employee.getName());
		}

		if (employee.getEmail() != null) {
			existingEmployee.setEmail(employee.getEmail());
		}

		if (employee.getDepartment() != null) {
			existingEmployee.setDepartment(employee.getDepartment());
		}

		if (employee.getPosition() != null) {
			existingEmployee.setPosition(employee.getPosition());
		}

		if (employee.getSalary() != null) {
			existingEmployee.setSalary(employee.getSalary());
		}

		if (employee.getDateOfJoining() != null) {
			existingEmployee.setDateOfJoining(employee.getDateOfJoining());
		}

		return employeeRepo.save(existingEmployee);
	}

	public void deleteEmployeeById(Long id) {
		Employee emp = employeeRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
		employeeRepo.delete(emp);

	}

	public Page<Employee> getEmployeeList(Pageable pageable) {
		// TODO Auto-generated method stub
		return employeeRepo.findAll(pageable);
	}

}
