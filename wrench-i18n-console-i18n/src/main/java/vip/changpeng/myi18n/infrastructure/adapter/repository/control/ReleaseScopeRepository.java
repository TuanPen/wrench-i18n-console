package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseScopeRepository;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseScopeEntity;
import vip.changpeng.myi18n.infrastructure.dao.IReleaseScopeDao;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleaseScopePO;

import java.util.List;
import java.util.Optional;

@Repository
public class ReleaseScopeRepository implements IReleaseScopeRepository {

    @Resource
    private IReleaseScopeDao releaseScopeDao;

    @Override
    public List<ReleaseScopeEntity> listAll() {
        return releaseScopeDao.selectAll().stream().map(this::toEntity).toList();
    }

    @Override
    public Optional<ReleaseScopeEntity> find(String scope) {
        return scope == null ? Optional.empty()
                : Optional.ofNullable(releaseScopeDao.selectByScope(scope)).map(this::toEntity);
    }

    @Override
    public void upsert(ReleaseScopeEntity e) {
        ReleaseScopePO po = toPO(e);
        if (releaseScopeDao.selectByScope(e.getScope()) == null) {
            releaseScopeDao.insert(po);
        } else {
            releaseScopeDao.update(po);
        }
    }

    @Override
    public void delete(String scope) {
        if (scope != null) {
            releaseScopeDao.delete(scope);
        }
    }

    private ReleaseScopePO toPO(ReleaseScopeEntity e) {
        return ReleaseScopePO.builder()
                .scope(e.getScope()).name(e.getName()).description(e.getDescription())
                .defaultLocale(e.getDefaultLocale())
                .enabled(Boolean.FALSE.equals(e.getEnabled()) ? 0 : 1)
                .createdBy(e.getCreatedBy()).createTime(e.getCreateTime())
                .updatedBy(e.getUpdatedBy()).updateTime(e.getUpdateTime()).build();
    }

    private ReleaseScopeEntity toEntity(ReleaseScopePO p) {
        return ReleaseScopeEntity.builder()
                .scope(p.getScope()).name(p.getName()).description(p.getDescription())
                .defaultLocale(p.getDefaultLocale())
                .enabled(p.getEnabled() == null || p.getEnabled() == 1)
                .createdBy(p.getCreatedBy()).createTime(p.getCreateTime())
                .updatedBy(p.getUpdatedBy()).updateTime(p.getUpdateTime()).build();
    }
}
