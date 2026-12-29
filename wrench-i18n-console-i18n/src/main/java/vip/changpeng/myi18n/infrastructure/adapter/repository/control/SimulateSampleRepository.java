package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.release.adapter.repository.ISimulateSampleRepository;
import vip.changpeng.myi18n.domain.release.model.entity.SimulateSampleEntity;
import vip.changpeng.myi18n.infrastructure.dao.ISimulateSampleDao;
import vip.changpeng.myi18n.infrastructure.dao.po.SimulateSamplePO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class SimulateSampleRepository implements ISimulateSampleRepository {

    @Resource
    private ISimulateSampleDao simulateSampleDao;

    @Override
    public List<SimulateSampleEntity> list(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 200));
        List<SimulateSampleEntity> result = new ArrayList<>();
        for (SimulateSamplePO po : simulateSampleDao.selectRecent(safeLimit)) {
            result.add(toEntity(po));
        }
        return result;
    }

    @Override
    public SimulateSampleEntity save(SimulateSampleEntity entity) {
        SimulateSamplePO po = toPO(entity);
        if (po.getId() == null) {
            po.setCreateTime(po.getCreateTime() == null ? LocalDateTime.now() : po.getCreateTime());
            simulateSampleDao.insert(po);
            return findAfterWrite(po.getId());
        }
        if (simulateSampleDao.update(po) == 0) {
            throw new AppException(ResponseCode.NOT_FOUND, "simulate sample not found: " + po.getId());
        }
        return findAfterWrite(po.getId());
    }

    private SimulateSampleEntity findAfterWrite(Long id) {
        SimulateSamplePO po = simulateSampleDao.selectById(id);
        return po == null ? null : toEntity(po);
    }

    @Override
    public void delete(Long id) {
        simulateSampleDao.delete(id);
    }

    private static SimulateSamplePO toPO(SimulateSampleEntity e) {
        return SimulateSamplePO.builder()
                .id(e.getId())
                .name(e.getName())
                .route(e.getRoute() == null ? "" : e.getRoute())
                .contentType(e.getContentType() == null ? "application/json" : e.getContentType())
                .locale(e.getLocale())
                .acceptLanguage(e.getAcceptLanguage())
                .userLocale(e.getUserLocale())
                .cookieLocale(e.getCookieLocale())
                .routeDefaultLocale(e.getRouteDefaultLocale())
                .optOut(Boolean.TRUE.equals(e.getOptOut()) ? 1 : 0)
                .body(e.getBody() == null ? "" : e.getBody())
                .createdBy(e.getCreatedBy() == null ? "" : e.getCreatedBy())
                .createTime(e.getCreateTime())
                .build();
    }

    private static SimulateSampleEntity toEntity(SimulateSamplePO po) {
        return SimulateSampleEntity.builder()
                .id(po.getId())
                .name(po.getName())
                .route(po.getRoute())
                .contentType(po.getContentType())
                .locale(po.getLocale())
                .acceptLanguage(po.getAcceptLanguage())
                .userLocale(po.getUserLocale())
                .cookieLocale(po.getCookieLocale())
                .routeDefaultLocale(po.getRouteDefaultLocale())
                .optOut(po.getOptOut() != null && po.getOptOut() == 1)
                .body(po.getBody())
                .createdBy(po.getCreatedBy())
                .createTime(po.getCreateTime())
                .build();
    }
}
