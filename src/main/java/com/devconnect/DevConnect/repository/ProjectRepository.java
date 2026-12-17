package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByOwner_DeveloperIdAndProjectTitle(Long developerId, String projectTitle);

    boolean existsByOwner_DeveloperIdAndProjectTitleAndProjectIdNot(
            Long developerId, String projectTitle, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    // LEFT JOIN so that owned projects with no member rows are still returned
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m "
            + "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findOwnedOrJoinedBy(@Param("developerId") Long developerId);
}
