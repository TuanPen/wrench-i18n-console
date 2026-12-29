package vip.changpeng.myi18n.domain.catalog.service.namespace;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.INamespaceRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.catalog.model.valobj.MissingPolicyEnumVO;
import vip.changpeng.myi18n.domain.catalog.service.INamespaceService;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class NamespaceServiceImpl implements INamespaceService {

    private static final Pattern NAMESPACE = Pattern.compile("[a-z][a-z0-9_-]{0,63}");

    @Resource
    private INamespaceRepository namespaceRepository;

    @Override
    public List<NamespaceAggregate> list() {
        return namespaceRepository.listAll();
    }

    @Override
    public NamespaceAggregate create(NamespaceAggregate aggregate) {
        String namespace = requireValidNamespace(aggregate);
        if (namespaceRepository.findByName(namespace).isPresent()) {
            throw new AppException(ResponseCode.CONFLICT, "namespace already exists: " + namespace);
        }
        LocalDateTime now = LocalDateTime.now();
        NamespaceAggregate normalized = normalize(aggregate, namespace, now, now);
        namespaceRepository.save(normalized);
        return namespaceRepository.findByName(namespace).orElse(normalized);
    }

    @Override
    public NamespaceAggregate save(NamespaceAggregate aggregate) {
        String namespace = requireValidNamespace(aggregate);
        NamespaceAggregate existing = namespaceRepository.findByName(namespace)
                .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND, "namespace not found: " + namespace));
        LocalDateTime now = LocalDateTime.now();
        NamespaceAggregate normalized = normalize(aggregate, namespace, existing.getCreateTime() == null ? now : existing.getCreateTime(), now);
        namespaceRepository.save(normalized);
        return namespaceRepository.findByName(namespace).orElse(normalized);
    }

    private String requireValidNamespace(NamespaceAggregate aggregate) {
        if (aggregate == null || aggregate.getNamespace() == null || aggregate.getNamespace().isBlank()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "namespace is required");
        }
        String namespace = aggregate.getNamespace().trim();
        if (!NAMESPACE.matcher(namespace).matches()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "invalid namespace: " + namespace);
        }
        return namespace;
    }

    private NamespaceAggregate normalize(NamespaceAggregate aggregate, String namespace,
                                         LocalDateTime createTime, LocalDateTime updateTime) {
        return NamespaceAggregate.builder()
                .namespace(namespace)
                .appChannel(aggregate.getAppChannel() == null ? "" : aggregate.getAppChannel().trim())
                .missingPolicy(aggregate.getMissingPolicy() == null
                        ? MissingPolicyEnumVO.DEFAULT_LOCALE : aggregate.getMissingPolicy())
                .embeddedMarkerEnabled(aggregate.getEmbeddedMarkerEnabled() != null && aggregate.getEmbeddedMarkerEnabled())
                .description(aggregate.getDescription() == null ? "" : aggregate.getDescription().trim())
                .enabled(aggregate.getEnabled() == null || aggregate.getEnabled())
                .createTime(createTime)
                .updateTime(updateTime)
                .build();
    }
}
