package org.nrg.dcm.xnat.daos;

import org.apache.commons.lang3.StringUtils;
import org.nrg.framework.constants.Scope;
import org.nrg.framework.orm.hibernate.AbstractHibernateDAO;
import org.nrg.dcm.xnat.entities.DicomMappingEntity;
import org.nrg.framework.orm.hibernate.QueryBuilder;
import org.springframework.stereotype.Repository;

import javax.annotation.Nullable;
import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DicomMappingEntityDao extends AbstractHibernateDAO<DicomMappingEntity> {
    /**
     * Find entities with project scope and matching projectid OR in site scope (and not overridden by project)
     *
     * @param project  the project or null to only search site scope
     * @param property the property
     * @param value    the value
     *
     * @return list of matching entities or null if none configured
     */
    @Nullable
    public List<DicomMappingEntity> findInScopeByProperty(@Nullable String project, String property, String value) {
        QueryBuilder<DicomMappingEntity> builder    = newQueryBuilder();
        List<Predicate>                  predicates = new ArrayList<>();

        final Predicate propertyCriteria = builder.eq(property, value);
        final Predicate siteScopeCriteria = builder.eq("scope", Scope.Site);

        predicates.add(propertyCriteria);
        if (StringUtils.isBlank(project)) {
            predicates.add(siteScopeCriteria);
        }

        if (StringUtils.isBlank(project)) {
            predicates.add(siteScopeCriteria);
        } else {
            String dicomTagProperty = "dicomTag";

            // project scope and id matches
            predicates.add(builder.and(builder.eq("scope", Scope.Project),
                                       builder.eq("scopeObjectId", project)));

            // only retrieve site scope matches if they're for different DICOM tags, so first get dicom tags covered
            // by project scope mappings
            /*
            DetachedCriteria subquery = DetachedCriteria.forClass(DicomMappingEntity.class);
            subquery.add(propertyCriteria)
                    .add(projectScopeCriteria)
                    .setProjection(Projections.property(dicomTagProperty));

            // and then exclude them from the site scope results
            LogicalExpression restrictedSiteScope = Restrictions.and(siteScopeCriteria,
                                                                     Subqueries.propertiesNotIn(new String[]{dicomTagProperty}, subquery));

            criteria.add(Restrictions.or(projectScopeCriteria, restrictedSiteScope));
            */
        }

        builder.where(predicates.toArray(new Predicate[0]));

        List<DicomMappingEntity> list = builder.getResults();
        return list != null && !list.isEmpty() ? list : null;
    }
}
