package com.skillmanagement.repository;

import com.skillmanagement.model.AssessmentCampaign;
import com.skillmanagement.model.CampaignStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentCampaignRepository extends JpaRepository<AssessmentCampaign, Long> {
    List<AssessmentCampaign> findByStatus(CampaignStatus status);
}