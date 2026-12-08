package com.genericsoftware.regplatform.core.repository.teammember;

import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for TeamMember entities.
 *
 * @since 1.0
 */
@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, UUID> {

    Optional<TeamMember> findByUsernameIgnoreCase(String username);

    Optional<TeamMember> findByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCaseAndIdNot(String username, UUID id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    List<TeamMember> findByActive(Boolean active);

    List<TeamMember> findByIdIn(List<UUID> ids);
}
