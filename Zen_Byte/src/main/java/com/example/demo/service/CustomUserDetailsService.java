package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.User;

import com.example.demo.model.Employee;
import com.example.demo.repo.EmployeeRepositary;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private EmployeeRepositary employeeRepo;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

		Employee employee = employeeRepo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return User.builder().username(employee.getEmail()).password(employee.getPassword()).authorities("ROLE_USER").build();
	}
}
