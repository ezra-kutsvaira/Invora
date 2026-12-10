package com.ezra_anotida.invoice_maker.repository;

import com.ezra_anotida.invoice_maker.entity.OrganizationMembership;
import com.ezra_anotida.invoice_maker.entity.Organization;
import com.ezra_anotida.invoice_maker.enums.MembershipStatus;
import com.ezra_anotida.invoice_maker.enums.OrganizationRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizationMembershipRepository extends JpaRepository<OrganizationMembership, Long> {

    Optional<OrganizationMembership> findByIdAndOrganizationId(Long id, Long organizationId);

    Optional<OrganizationMembership> findByOrganizationIdAndUserId(Long organizationId, Long userId);

    @EntityGraph(attributePaths = {"organization", "user"})
    Optional<OrganizationMembership> findByOrganizationIdAndUserIdAndStatus(Long organizationId, Long userId, MembershipStatus membershipStatus);

    boolean existsByOrganizationIdAndUserId(Long organizationId, Long userId);

    boolean existsByOrganizationIdAndUserIdAndStatus(Long organizationId, Long userId, MembershipStatus membershipStatus);

    Page<OrganizationMembership> findByOrganizationId(Long organizationId, Pageable pageable);

    Page<OrganizationMembership> findByOrganizationIdAndStatus(Long organizationId, MembershipStatus status, Pageable pageable);

    long countByOrganizationIdAndRoleAndStatus(Long organizationId, OrganizationRole organizationRole , MembershipStatus membershipStatus);

    @org.springframework.data.jpa.repository.Query("""
            SELECT membership.organization
            FROM OrganizationMembership membership
            WHERE membership.user.id = :userId
              AND membership.status = :membershipStatus
              AND membership.organization.status = :organizationStatus
            """)
    Page<Organization> findOrganizationsForUser(
            @org.springframework.data.repository.query.Param("userId") Long userId,
            @org.springframework.data.repository.query.Param("membershipStatus") MembershipStatus membershipStatus,
            @org.springframework.data.repository.query.Param("organizationStatus") com.ezra_anotida.invoice_maker.enums.OrganizationStatus organizationStatus,
            Pageable pageable
    );

    @org.springframework.data.jpa.repository.Query("""
            SELECT membership.organization
            FROM OrganizationMembership membership
            WHERE membership.user.id = :userId
              AND membership.status = :membershipStatus
              AND membership.organization.status = :organizationStatus
              AND LOWER(membership.organization.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Organization> searchOrganizationsForUser(
            @org.springframework.data.repository.query.Param("userId") Long userId,
            @org.springframework.data.repository.query.Param("membershipStatus") MembershipStatus membershipStatus,
            @org.springframework.data.repository.query.Param("organizationStatus") com.ezra_anotida.invoice_maker.enums.OrganizationStatus organizationStatus,
            @org.springframework.data.repository.query.Param("keyword") String keyword,
            Pageable pageable
    );
}
