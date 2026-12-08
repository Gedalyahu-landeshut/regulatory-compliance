package com.genericsoftware.regplatform.core.domain.teammember;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * TeamMember entity representing a user that can be assigned to a Formulation Project team.
 *
 * <p>
 * Identity is delegated to Keycloak: {@code username} is the Keycloak {@code preferred_username} and {@code email} is
 * the Keycloak {@code email} claim, unique so that the authenticated user can be matched back to a row (email first,
 * since it is stable across username changes; see {@code TeamMemberService#findOrCreateByUsernameAndEmail}). Rows are
 * usually created lazily the first time a username is assigned to a project team, but can also be pre-provisioned or
 * edited directly via the admin console ({@code /v1/team-members} full CRUD).
 *
 * @since 1.0
 */
@Entity
@Table(name = "team_member")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamMember extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "username", nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "email", unique = true, length = 255)
    private String email;

    @Column(name = "display_name", nullable = false, length = 255)
    private String displayName;

    @Column(name = "initials", nullable = false, length = 10)
    private String initials;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
