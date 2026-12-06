package com.abcstaffcare.abc_staffcare.dto;

public record EmployeeProfileView(
        Long id,
        String employeeNumber,
        String fullName,
        String email,
        String phoneNumber,
        String designation,
        String departmentName) {
}
