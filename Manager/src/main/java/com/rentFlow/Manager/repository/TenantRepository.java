package com.rentFlow.Manager.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.rentFlow.Manager.entity.Profile;
import com.rentFlow.Manager.entity.Property;
import com.rentFlow.Manager.entity.Tenant;
import com.rentFlow.Manager.enums.TenantStatus;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    List<Tenant> findByOwner(Profile owner);

    List<Tenant> findByOwnerAndStatus(Profile owner, TenantStatus status);

    List<Tenant> findByProperty(Property property);

    Optional<Tenant> findByIdAndOwner(UUID id, Profile owner);

    boolean existsByPropertyAndUnitNumber(Property property, String unitNumber);

    @Query("SELECT t FROM Tenant t WHERE t.owner = :owner AND " +
           "LOWER(t.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Tenant> searchByName(Profile owner, String name);
    
    Optional<Tenant> findByWhatsappNumber(String whatsappNumber);
    Optional<Tenant> findByPhone(String phone);
}