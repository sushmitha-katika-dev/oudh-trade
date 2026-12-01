package com.oudhtrade.service.impl;

import com.oudhtrade.entity.Checklist;
import com.oudhtrade.entity.ChecklistVersion;
import com.oudhtrade.enums.ChecklistStatus;
import com.oudhtrade.enums.VersionStatus;
import com.oudhtrade.util.ValidationUtil;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

final class ChecklistSpecification {

    private ChecklistSpecification() {
    }

    static Specification<Checklist> filterBy(
            String country,
            String role,
            String condition,
            String region,
            String status,
            String search) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));

            Join<Object, Object> countryJoin = root.join("country", JoinType.INNER);
            Join<Object, Object> roleJoin = root.join("role", JoinType.INNER);
            Join<Object, Object> regionJoin = root.join("region", JoinType.LEFT);
            Join<Object, Object> conditionJoin = root.join("condition", JoinType.LEFT);
            Join<Checklist, ChecklistVersion> draftJoin = root.join("activeDraftVersion", JoinType.LEFT);

            if (!ValidationUtil.isAllFilter(country, "all countries")) {
                predicates.add(matchLookup(cb, countryJoin, country));
            }
            if (!ValidationUtil.isAllFilter(role, "all roles")) {
                predicates.add(matchLookup(cb, roleJoin, role));
            }
            if (!ValidationUtil.isAllFilter(condition, "all conditions")) {
                predicates.add(matchLookup(cb, conditionJoin, condition));
            }
            if (!ValidationUtil.isAllFilter(region, "all regions")) {
                predicates.add(matchLookup(cb, regionJoin, region));
            }
            if (!ValidationUtil.isAllFilter(status, "all statuses")) {
                String normalized = status.trim().toUpperCase().replace(' ', '_');
                ChecklistStatus target = ChecklistStatus.valueOf(normalized);
                if (target == ChecklistStatus.DRAFT) {
                    predicates.add(cb.or(
                            cb.equal(root.get("status"), ChecklistStatus.DRAFT),
                            cb.equal(draftJoin.get("status"), VersionStatus.DRAFT)));
                } else if (target == ChecklistStatus.WAITING_FOR_APPROVAL) {
                    predicates.add(cb.or(
                            cb.equal(root.get("status"), ChecklistStatus.WAITING_FOR_APPROVAL),
                            cb.equal(draftJoin.get("status"), VersionStatus.WAITING_FOR_APPROVAL)));
                } else {
                    predicates.add(cb.equal(root.get("status"), target));
                }
            }
            if (ValidationUtil.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(countryJoin.get("name")), pattern),
                        cb.like(cb.lower(roleJoin.get("name")), pattern),
                        cb.like(cb.lower(cb.coalesce(regionJoin.get("name"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(conditionJoin.get("name"), "")), pattern)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate matchLookup(
            jakarta.persistence.criteria.CriteriaBuilder cb,
            Join<Object, Object> join,
            String value) {
        UUID uuid = ValidationUtil.parseUuidOrNull(value);
        if (uuid != null) {
            return cb.equal(join.get("id"), uuid);
        }
        String lower = value.trim().toLowerCase();
        return cb.or(
                cb.equal(cb.lower(join.get("name")), lower),
                cb.equal(cb.lower(join.get("code")), lower));
    }
}
