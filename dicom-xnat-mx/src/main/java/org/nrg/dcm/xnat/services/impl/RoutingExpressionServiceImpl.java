package org.nrg.dcm.xnat.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.nrg.dcm.xnat.daos.RoutingExpressionEntityDao;
import org.nrg.dcm.xnat.entities.RoutingExpressionEntity;
import org.nrg.dcm.xnat.services.RoutingExpressionService;
import org.nrg.framework.orm.hibernate.AbstractHibernateEntityService;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RoutingExpressionServiceImpl extends AbstractHibernateEntityService<RoutingExpressionEntity, RoutingExpressionEntityDao> implements RoutingExpressionService {

    @Override
    public List<RoutingExpressionEntity> getRoutingExpressions() {
        return getDao().findAll();
    }

    public List<RoutingExpressionEntity> getProjectExpressions() {
        return getDao().findAll().stream()
                .filter( re -> RoutingExpressionEntity.Type.PROJECT.name().equals(re.getRoutingType())).collect(Collectors.toList());
    }

    public List<RoutingExpressionEntity> getSubjectExpressions() {
        return getDao().findAll().stream()
                .filter( re -> RoutingExpressionEntity.Type.SUBJECT.name().equals(re.getRoutingType())).collect(Collectors.toList());
    }

    public List<RoutingExpressionEntity> getSessionExpressions()  {
        return getDao().findAll().stream()
                .filter( re -> RoutingExpressionEntity.Type.SESSION.name().equals(re.getRoutingType())).collect(Collectors.toList());
    }

    public List<RoutingExpressionEntity> getAutoArchiveExpressions() {
        return getDao().findAll().stream()
                .filter( re -> RoutingExpressionEntity.Type.AA.name().equals(re.getRoutingType())).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void createOrUpdate(RoutingExpressionEntity routingExpressionEntity) {
        getDao().saveOrUpdate( routingExpressionEntity);
    }

    @Override
    public void delete( RoutingExpressionEntity routingExpressionEntity) {
        getDao().delete( routingExpressionEntity);
    }

}
