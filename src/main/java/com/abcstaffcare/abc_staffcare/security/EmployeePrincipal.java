package com.abcstaffcare.abc_staffcare.security;

import com.abcstaffcare.abc_staffcare.entity.Employee;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public final class EmployeePrincipal implements UserDetails, CredentialsContainer {

    private final Long employeeId;
    private final String employeeNumber;
    private final String fullName;
    private final String email;
    private final String designation;
    private final String departmentName;
    private String passwordHash;
    private final Employee.Role role;
    private final Employee.AccountStatus accountStatus;

    public EmployeePrincipal(Employee employee) {
        this.employeeId = employee.getId();
        this.employeeNumber = employee.getEmployeeNumber();
        this.fullName = employee.getFullName();
        this.email = employee.getEmail();
        this.designation = employee.getDesignation();
        this.departmentName = employee.getDepartment() == null
                ? null
                : employee.getDepartment().getName();
        this.passwordHash = employee.getPasswordHash();
        this.role = employee.getRole();
        this.accountStatus = employee.getAccountStatus();
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getDesignation() {
        return designation;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public void eraseCredentials() {
        passwordHash = null;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return accountStatus == Employee.AccountStatus.ACTIVE;
    }
}
