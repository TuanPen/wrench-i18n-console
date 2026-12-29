package vip.changpeng.myi18n.cases.release.impl;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.api.dto.admin.MissingKeyStatDTO;
import vip.changpeng.myi18n.api.dto.inner.MissingKeyReportDTO;
import vip.changpeng.myi18n.cases.release.IMissingKeyStatCase;
import vip.changpeng.myi18n.domain.runtime.adapter.repository.IMissingKeyRepository;
import vip.changpeng.myi18n.domain.runtime.model.entity.MissingKeyStatEntity;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MissingKeyStatCaseImpl implements IMissingKeyStatCase {

    private static final int MAX_BATCH = 5000;

    @Resource
    private IMissingKeyRepository missingKeyRepository;

    @Override
    public void report(List<MissingKeyReportDTO> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        if (items.size() > MAX_BATCH) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "report batch too large: " + items.size());
        }
        LocalDateTime now = LocalDateTime.now();
        List<MissingKeyStatEntity> entities = new ArrayList<>();
        for (MissingKeyReportDTO item : items) {
            if (item == null || isBlank(item.getNamespace()) || isBlank(item.getKey())
                    || isBlank(item.getLocale()) || item.getCount() <= 0) {
                continue;
            }
            entities.add(MissingKeyStatEntity.builder()
                    .namespace(item.getNamespace().trim())
                    .key(item.getKey().trim())
                    .locale(item.getLocale().trim())
                    .missingCount(item.getCount())
                    .firstSeen(now)
                    .lastSeen(now)
                    .build());
        }
        if (!entities.isEmpty()) {
            missingKeyRepository.batchAccumulate(entities);
        }
    }

    @Override
    public List<MissingKeyStatDTO> list(String namespace, int limit) {
        return missingKeyRepository.listTop(namespace, limit).stream()
                .map(e -> MissingKeyStatDTO.builder()
                        .namespace(e.getNamespace())
                        .key(e.getKey())
                        .locale(e.getLocale())
                        .missingCount(e.getMissingCount())
                        .firstSeen(e.getFirstSeen())
                        .lastSeen(e.getLastSeen())
                        .build())
                .toList();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
