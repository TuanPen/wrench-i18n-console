package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.runtime.adapter.repository.IMissingKeyRepository;
import vip.changpeng.myi18n.domain.runtime.model.entity.MissingKeyStatEntity;
import vip.changpeng.myi18n.infrastructure.dao.IMissingKeyStatDao;
import vip.changpeng.myi18n.infrastructure.dao.po.MissingKeyStatPO;

import java.util.ArrayList;
import java.util.List;

@Repository
public class MissingKeyRepository implements IMissingKeyRepository {

    @Resource
    private IMissingKeyStatDao missingKeyStatDao;

    @Override
    public void batchAccumulate(List<MissingKeyStatEntity> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        List<MissingKeyStatPO> pos = new ArrayList<>();
        for (MissingKeyStatEntity item : items) {
            pos.add(MissingKeyStatPO.builder()
                    .namespace(item.getNamespace())
                    .keyName(item.getKey())
                    .locale(item.getLocale())
                    .missingCount(item.getMissingCount())
                    .firstSeen(item.getFirstSeen())
                    .lastSeen(item.getLastSeen())
                    .build());
        }
        missingKeyStatDao.batchAccumulate(pos);
    }

    @Override
    public List<MissingKeyStatEntity> listTop(String namespace, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        List<MissingKeyStatEntity> result = new ArrayList<>();
        for (MissingKeyStatPO po : missingKeyStatDao.selectTop(namespace, safeLimit)) {
            result.add(MissingKeyStatEntity.builder()
                    .namespace(po.getNamespace())
                    .key(po.getKeyName())
                    .locale(po.getLocale())
                    .missingCount(po.getMissingCount() == null ? 0 : po.getMissingCount())
                    .firstSeen(po.getFirstSeen())
                    .lastSeen(po.getLastSeen())
                    .build());
        }
        return result;
    }
}
