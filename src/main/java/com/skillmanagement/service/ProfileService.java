package com.skillmanagement.service;

import com.skillmanagement.dto.SkillProfileDTO;
import com.skillmanagement.model.SkillScore;
import com.skillmanagement.model.User;
import com.skillmanagement.repository.SkillScoreRepository;
import com.skillmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final SkillScoreRepository scoreRepository;
    private final UserRepository userRepository;

    public List<SkillProfileDTO> getUserProfile(Long userId) {
        List<SkillScore> scores = scoreRepository.findLatestByUserId(userId);

        return scores.stream()
                .map(score -> new SkillProfileDTO(
                        score.getSkill().getId(),
                        score.getSkill().getName(),
                        score.getSkill().getCategory().toString(),
                        score.getCalibratedLevel(),
                        score.getUncertaintyLower(),
                        score.getUncertaintyUpper(),
                        score.getConfidenceIndex(),
                        score.getExplanation()
                ))
                .collect(Collectors.toList());
    }
}