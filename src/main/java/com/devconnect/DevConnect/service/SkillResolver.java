package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Turns the skill IDs of a request into Skill entities. */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<Long> skillIds) {
        List<Skill> skills = new ArrayList<>();
        if (skillIds == null) {
            return skills;
        }
        for (Long id : skillIds.stream().distinct().toList()) {
            skills.add(skillRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", id)));
        }
        return skills;
    }
}
