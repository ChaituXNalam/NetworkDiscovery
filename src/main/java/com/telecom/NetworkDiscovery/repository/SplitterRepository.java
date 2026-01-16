package com.telecom.NetworkDiscovery.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.telecom.NetworkDiscovery.entity.Splitter;

public interface SplitterRepository extends JpaRepository<Splitter, Long> {
	
	@Query("SELECT s FROM Splitter s WHERE s.usedPorts < s.portCapacity")
    List<Splitter> findAvailableSplitters();
	
	@Query("SELECT s FROM Splitter s WHERE s.fdh.region = :region AND s.usedPorts < s.portCapacity")
    List<Splitter> findAvailableByRegion(@Param("region") String region);
}