package com.genericsoftware.regplatform.core.domain.project;

import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

/**
 * Join entity linking a {@link Project} to a {@link TeamMember} with an attached free-text role.
 *
 * <p>
 * Modeled as a dedicated entity (rather than a plain {@code @ManyToMany}) because the join table carries a payload (the
 * member's role on this particular project), following the standard JPA idiom for many-to-many-with-attribute
 * relationships.
 *
 * @since 1.0
 */
@Entity
@Table(name = "project_team_member")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectTeamMember {

    @EmbeddedId
    private ProjectTeamMemberId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("projectId")
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @MapsId("teamMemberId")
    @JoinColumn(name = "team_member_id")
    private TeamMember teamMember;

    @Column(name = "role", length = 255)
    private String role;

    /**
     * Composite primary key for {@link ProjectTeamMember}.
     *
     * @since 1.0
     */
    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @EqualsAndHashCode
    public static class ProjectTeamMemberId implements Serializable {

        @Column(name = "project_id")
        private UUID projectId;

        @Column(name = "team_member_id")
        private UUID teamMemberId;
    }
}
