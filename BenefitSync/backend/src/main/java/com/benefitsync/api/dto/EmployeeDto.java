package com.benefitsync.api.dto;

import com.benefitsync.api.model.Employee;

/** API shape of an employee (same JSON fields as before the move to JPA). */
public record EmployeeDto(String id, String firstName, String lastName, String department) {
    public static EmployeeDto from(Employee employee) {
        return new EmployeeDto(employee.getId(), employee.getFirstName(), employee.getLastName(), employee.getDepartment());
    }
}
