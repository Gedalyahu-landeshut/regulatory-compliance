package com.genericsoftware.regplatform.core.domain.inventory;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Regulatory Note entity for substances.
 *
 * <p>
 * Represents regulatory notes and comments added to substances. Multiple notes can be added per substance with full
 * audit trail (who created/modified and when).
 *
 * @since 1.0
 */
@Entity
@Table(name = "regulatory_note",
        indexes = {@Index(name = "idx_regulatory_note_substance_id", columnList = "substance_id"),
                @Index(name = "idx_regulatory_note_created_date", columnList = "created_date")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegulatoryNote extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "substance_id", nullable = false)
    private Substance substance;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * Gets the note ID.
     *
     * @return the UUID identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the note ID.
     *
     * @param id the UUID identifier
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Gets the substance.
     *
     * @return the substance
     */
    public Substance getSubstance() {
        return substance;
    }

    /**
     * Sets the substance.
     *
     * @param substance the substance
     */
    public void setSubstance(Substance substance) {
        this.substance = substance;
    }

    /**
     * Gets the note content.
     *
     * @return the content
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the note content.
     *
     * @param content the content
     */
    public void setContent(String content) {
        this.content = content;
    }
}
