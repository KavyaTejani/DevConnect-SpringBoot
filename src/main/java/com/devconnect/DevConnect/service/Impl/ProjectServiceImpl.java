package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponses(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponses(projectRepository.findBySkillName(skill));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // Unknown developer is a 404; a developer with no projects is an empty list
        findDeveloper(developerId);
        return toResponses(projectRepository.findOwnedOrJoinedBy(developerId));
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = findDeveloper(request.getOwnerId());
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitle(
                owner.getDeveloperId(), request.getProjectTitle())) {
            throw duplicateTitle();
        }

        Project project = new Project();
        applyAllFields(project, owner, request);
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        Developer owner = findDeveloper(request.getOwnerId());
        checkTitleFree(owner.getDeveloperId(), request.getProjectTitle(), id);

        applyAllFields(project, owner, request);
        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);

        // Work out the resulting owner and title before changing the entity
        Developer owner = request.getOwnerId() != null
                ? findDeveloper(request.getOwnerId())
                : project.getOwner();
        String title = request.getProjectTitle() != null
                ? request.getProjectTitle()
                : project.getProjectTitle();
        if (request.getOwnerId() != null || request.getProjectTitle() != null) {
            checkTitleFree(owner.getDeveloperId(), title, id);
        }

        project.setOwner(owner);
        project.setProjectTitle(title);
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getSkillIds() != null) {
            replaceTechStack(project, request.getSkillIds());
        }

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void applyAllFields(Project project, Developer owner, CreateProjectRequestDTO request) {
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        replaceTechStack(project, request.getSkillIds());
    }

    private void replaceTechStack(Project project, List<Long> skillIds) {
        List<Skill> skills = skillResolver.resolve(skillIds);
        // Project.setTechStack appends, so empty the current list first
        if (project.getTechStack() != null) {
            project.getTechStack().clear();
        }
        project.setTechStack(skills);
    }

    private void checkTitleFree(Long ownerId, String title, Long projectId) {
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleAndProjectIdNot(ownerId, title, projectId)) {
            throw duplicateTitle();
        }
    }

    private ConflictException duplicateTitle() {
        return new ConflictException("This developer already has a project with this title");
    }

    private List<ProjectResponseDTO> toResponses(List<Project> projects) {
        return projects.stream().map(ProjectResponseDTO::from).toList();
    }
}
