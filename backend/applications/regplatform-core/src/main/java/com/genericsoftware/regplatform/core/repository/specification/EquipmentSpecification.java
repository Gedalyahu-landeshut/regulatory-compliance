package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Specifications for searching {@link Equipment}.
 *
 * <p>
 * The search term is matched as literal, case-insensitive containment against the equipment name, its type name and its
 * site name - the three values the admin list shows - so {@code %} and {@code _} typed by the user stay ordinary
 * characters. An absent or blank term contributes no predicate.
 *
 * @since 1.0
 */
public final class EquipmentSpecification {

    private static final char ESCAPE = '\\';

    private EquipmentSpecification() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Builds the list specification.
     *
     * @param search optional free-text term
     * @return a specification selecting every equipment when no term is given
     */
    public static Specification<Equipment> search(Optional<String> search) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            search.map(String::trim).filter(term -> !term.isEmpty())
                    .ifPresent(term -> predicates.add(containsInNameOrRelations(root, builder, term)));
            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate containsInNameOrRelations(Root<Equipment> root, CriteriaBuilder builder, String term) {
        String pattern = "%" + escapeLike(term.toLowerCase(Locale.ROOT)) + "%";
        return builder.or(like(builder, root.<String>get("name"), pattern),
                like(builder, root.join("equipmentType").<String>get("name"), pattern),
                like(builder, root.join("site").<String>get("name"), pattern));
    }

    private static Predicate like(CriteriaBuilder builder, Expression<String> column, String pattern) {
        return builder.like(builder.lower(column), pattern, ESCAPE);
    }

    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
