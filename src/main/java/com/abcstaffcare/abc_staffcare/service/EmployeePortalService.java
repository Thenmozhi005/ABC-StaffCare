package com.abcstaffcare.abc_staffcare.service;

import com.abcstaffcare.abc_staffcare.dto.AnnouncementView;
import com.abcstaffcare.abc_staffcare.dto.EmployeeProfileView;
import com.abcstaffcare.abc_staffcare.entity.Announcement;
import com.abcstaffcare.abc_staffcare.entity.Employee;
import com.abcstaffcare.abc_staffcare.repository.AnnouncementRepository;
import com.abcstaffcare.abc_staffcare.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeePortalService {

    private final EmployeeRepository employeeRepository;
    private final AnnouncementRepository announcementRepository;

    public EmployeePortalService(
            EmployeeRepository employeeRepository,
            AnnouncementRepository announcementRepository) {
        this.employeeRepository = employeeRepository;
        this.announcementRepository = announcementRepository;
    }

    @Transactional(readOnly = true)
    public EmployeeProfileView getProfile(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalStateException("Authenticated employee no longer exists."));

        return new EmployeeProfileView(
                employee.getId(),
                employee.getEmployeeNumber(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getPhoneNumber(),
                employee.getDesignation(),
                employee.getDepartment() == null ? "Not assigned" : employee.getDepartment().getName()
        );
    }

    @Transactional(readOnly = true)
    public List<AnnouncementView> getActiveAnnouncements() {
        return announcementRepository.findByActiveTrueOrderByPublishedAtDesc().stream()
                .map(this::toView)
                .toList();
    }

    private AnnouncementView toView(Announcement announcement) {
        return new AnnouncementView(
                announcement.getTitle(),
                announcement.getDescription(),
                announcement.getPublishedAt()
        );
    }
}
