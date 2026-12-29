package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.INamespaceRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.catalog.model.valobj.MissingPolicyEnumVO;
import vip.changpeng.myi18n.infrastructure.dao.INamespaceDao;
import vip.changpeng.myi18n.infrastructure.dao.po.NamespacePO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NamespaceRepository implements INamespaceRepository {

    @Resource
    private INamespaceDao namespaceDao;

    @Override
    public List<NamespaceAggregate> listAll() {
        List<NamespaceAggregate> list = new ArrayList<>();
        for (NamespacePO po : namespaceDao.selectAll()) {
            list.add(toAggregate(po));
        }
        return list;
    }

    @Override
    public Optional<NamespaceAggregate> findByName(String namespace) {
        NamespacePO po = namespaceDao.selectByName(namespace);
        return po == null ? Optional.empty() : Optional.of(toAggregate(po));
    }

    @Override
    public void save(NamespaceAggregate aggregate) {
        LocalDateTime now = LocalDateTime.now();
        namespaceDao.upsert(NamespacePO.builder()
                .namespace(aggregate.getNamespace())
                .appChannel(aggregate.getAppChannel() == null ? "" : aggregate.getAppChannel())
                .missingPolicy(aggregate.getMissingPolicy() == null ? MissingPolicyEnumVO.DEFAULT_LOCALE.name() : aggregate.getMissingPolicy().name())
                .embeddedMarkerEnabled(Boolean.TRUE.equals(aggregate.getEmbeddedMarkerEnabled()) ? 1 : 0)
                .description(aggregate.getDescription() == null ? "" : aggregate.getDescription())
                .enabled(Boolean.FALSE.equals(aggregate.getEnabled()) ? 0 : 1)
                .createTime(aggregate.getCreateTime() == null ? now : aggregate.getCreateTime())
                .updateTime(aggregate.getUpdateTime() == null ? now : aggregate.getUpdateTime())
                .build());
    }

    private NamespaceAggregate toAggregate(NamespacePO po) {
        return NamespaceAggregate.builder()
                .namespace(po.getNamespace())
                .appChannel(po.getAppChannel() == null ? "" : po.getAppChannel())
                .missingPolicy(MissingPolicyEnumVO.valueOf(po.getMissingPolicy()))
                .embeddedMarkerEnabled(po.getEmbeddedMarkerEnabled() != null && po.getEmbeddedMarkerEnabled() == 1)
                .description(po.getDescription() == null ? "" : po.getDescription())
                .enabled(po.getEnabled() != null && po.getEnabled() == 1)
                .createTime(po.getCreateTime())
                .updateTime(po.getUpdateTime())
                .build();
    }
}
