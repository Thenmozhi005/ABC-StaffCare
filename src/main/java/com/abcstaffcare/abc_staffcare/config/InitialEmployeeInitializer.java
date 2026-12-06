package com.abcstaffcare.abc_staffcare.config;

import com.abcstaffcare.abc_staffcare.entity.Department;
import com.abcstaffcare.abc_staffcare.entity.Employee;
import com.abcstaffcare.abc_staffcare.repository.DepartmentRepository;
import com.abcstaffcare.abc_staffcare.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
public class InitialEmployeeInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(InitialEmployeeInitializer.class);

    private final Environment environment;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public InitialEmployeeInitializer(
            Environment environment,
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            PasswordEncoder passwordEncoder) {
        this.environment = environment;
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String email = environment.getProperty("STAFFCARE_INITIAL_EMPLOYEE_EMAIL");
        if (email == null || email.isBlank()) {
            logger.info("Initial employee bootstrap is not configured; no account was created.");
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);
        if (employeeRepository.findByEmailIgnoreCase(email).isPresent()) {
            logger.info("Initial employee account already exists; skipping bootstrap.");
            return;
        }

        String employeeNumber = required("STAFFCARE_INITIAL_EMPLOYEE_NUMBER");
        if (employeeRepository.existsByEmployeeNumber(employeeNumber)) {
            throw new IllegalStateException("Initial employee number is already assigned.");
        }

        Employee employee = new Employee();
        employee.setEmployeeNumber(employeeNumber);
        employee.setFullName(required("STAFFCARE_INITIAL_EMPLOYEE_NAME"));
        employee.setEmail(email);
        employee.setDesignation(required("STAFFCARE_INITIAL_EMPLOYEE_DESIGNATION"));
        employee.setPasswordHash(passwordEncoder.encode(requiredPassword()));
        employee.setRole(Employee.Role.EMPLOYEE);
        employee.setAccountStatus(Employee.AccountStatus.ACTIVE);

        String departmentName = environment.getProperty("STAFFCARE_INITIAL_EMPLOYEE_DEPARTMENT");
        if (departmentName != null && !departmentName.isBlank()) {
            Department department = departmentRepository.findByName(departmentName.trim())
                    .orElseThrow(() -> new IllegalStateException(
                            "Configured initial employee department does not exist."));
            employee.setDepartment(department);
        }

        employeeRepository.save(employee);
        logger.info("Initial employee account created for configured email.");
    }

    private String required(String variable) {
        String value = environment.getProperty(variable);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + variable);
        }
        return value.trim();
    }

    private String requiredPassword() {
        String password = environment.getProperty("STAFFCARE_INITIAL_EMPLOYEE_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Missing required environment variable: STAFFCARE_INITIAL_EMPLOYEE_PASSWORD");
        }
        return password;
    }
}
