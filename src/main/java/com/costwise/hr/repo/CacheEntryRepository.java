package com.costwise.hr.repo;

import com.costwise.hr.entity.CacheEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CacheEntryRepository extends JpaRepository<CacheEntry, Long> {
    List<CacheEntry> findByPolicyVersion(String policyVersion);
}
