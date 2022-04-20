package org.nrg.dcm.xnat.services;

import org.nrg.dcm.xnat.entities.RoutingExpressionEntity;

import java.util.List;

public interface RoutingExpressionService {

    List<RoutingExpressionEntity> getRoutingExpressions();
    List<RoutingExpressionEntity> getProjectExpressions();
    List<RoutingExpressionEntity> getSubjectExpressions();
    List<RoutingExpressionEntity> getSessionExpressions();
    List<RoutingExpressionEntity> getAutoArchiveExpressions();

    void createOrUpdate(final RoutingExpressionEntity routingExpressionEntity);

    void delete(long id);
}
