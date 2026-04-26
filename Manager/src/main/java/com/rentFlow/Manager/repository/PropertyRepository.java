package com.rentFlow.Manager.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentFlow.Manager.entity.Profile;
import com.rentFlow.Manager.entity.Property;

public interface PropertyRepository extends JpaRepository<Property, UUID> {
    List<Property> findByOwnerAndIsActiveTrue(Profile owner);
    List<Property> findByOwner(Profile owner);
    Optional<Property> findByIdAndOwner(UUID id, Profile owner);
    boolean existsByIdAndOwner(UUID id, Profile owner);
}