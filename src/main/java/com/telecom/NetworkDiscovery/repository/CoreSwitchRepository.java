package com.telecom.NetworkDiscovery.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.telecom.NetworkDiscovery.entity.CoreSwitch;

public interface CoreSwitchRepository extends JpaRepository<CoreSwitch, Long> {
}