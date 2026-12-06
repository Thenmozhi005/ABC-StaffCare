
package com.abcstaffcare.abc_staffcare.repository;

import com.abcstaffcare.abc_staffcare.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository
        extends JpaRepository<Announcement, Long> {

    List<Announcement> findByActiveTrue();

    List<Announcement> findByActiveTrueOrderByPublishedAtDesc();

    List<Announcement> findByCreatedById(Long employeeId);
}
