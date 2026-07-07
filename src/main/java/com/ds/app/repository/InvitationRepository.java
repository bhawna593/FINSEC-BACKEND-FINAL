package com.ds.app.repository;

import com.ds.app.entity.Invitation;
import com.ds.app.entity.Invitation.InvitationStatus;
import com.ds.app.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    Optional<Invitation> findByToken(String token);
    List<Invitation> findByEmail(String email);
    List<Invitation> findByStatus(InvitationStatus status);
    Optional<Invitation> findByTokenAndStatus(String token, InvitationStatus status);
    List<Invitation> findAllByOrderByCreatedAtDesc();
    List<Invitation> findByCompanyOrderByCreatedAtDesc(Company company);
    List<Invitation> findByCreatedByUserIdOrderByCreatedAtDesc(String createdByUserId);
    Optional<Invitation> findByIdAndCreatedByUserId(Long id, String createdByUserId);
}
