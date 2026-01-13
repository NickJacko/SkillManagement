package com.skillmanagement.repository;

import com.skillmanagement.model.ModuleType;
import com.skillmanagement.model.ResponseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponseItemRepository extends JpaRepository<ResponseItem, Long> {
    List<ResponseItem> findBySessionId(Long sessionId);
    List<ResponseItem> findBySessionIdAndModuleType(Long sessionId, ModuleType moduleType);
}