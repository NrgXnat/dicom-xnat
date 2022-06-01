package org.nrg.dcm.id;

import java.util.ArrayList;
import java.util.List;

public class RoutingExpressionFromStringProvider implements RoutingExpressionProvider {
    private List<String> _expressions;

    public RoutingExpressionFromStringProvider() {
        this( new ArrayList<>());
    }

    public List<String> getExpressions() {
        return _expressions;
    }

    public void setExpressions(List<String> expressions) {
        _expressions = expressions;
    }

    public RoutingExpressionFromStringProvider(List<String> expressions) {
        _expressions = expressions;
    }
    @Override
    public List<String> provide(CompositeDicomObjectIdentifier.ExtractorType type) {
        return _expressions;
    }

    @Override
    public List<String> provide() {
        return _expressions;
    }
}
