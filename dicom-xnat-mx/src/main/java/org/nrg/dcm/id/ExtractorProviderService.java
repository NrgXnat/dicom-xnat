package org.nrg.dcm.id;

import org.nrg.dcm.Extractor;

import java.util.List;

public interface ExtractorProviderService {
    List<Extractor> provide(CompositeDicomObjectIdentifier.ExtractorType type);
}
