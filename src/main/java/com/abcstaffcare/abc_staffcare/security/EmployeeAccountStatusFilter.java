package com.abcstaffcare.abc_staffcare.security;

import com.abcstaffcare.abc_staffcare.entity.Employee;
import com.abcstaffcare.abc_staffcare.repository.EmployeeRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class EmployeeAccountStatusFilter extends OncePerRequestFilter {

    private final EmployeeRepository employeeRepository;

    public EmployeeAccountStatusFilter(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof EmployeePrincipal principal) {
            Employee employee = employeeRepository.findById(principal.getEmployeeId()).orElse(null);
            if (employee == null || employee.getAccountStatus() != Employee.AccountStatus.ACTIVE) {
                SecurityContextHolder.clearContext();
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }

                if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }
                if (!request.getRequestURI().equals(request.getContextPath() + "/login")) {
                    response.sendRedirect(request.getContextPath() + "/login?disabled");
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
