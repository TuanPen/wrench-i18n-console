package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.collab.adapter.repository.IGlossaryRepository;
import vip.changpeng.myi18n.domain.collab.model.entity.GlossaryTermEntity;
import vip.changpeng.myi18n.infrastructure.dao.IGlossaryDao;
import vip.changpeng.myi18n.infrastructure.dao.po.GlossaryTermPO;

import java.util.List;
import java.util.Optional;

@Repository
public class GlossaryRepository implements IGlossaryRepository {

    @Resource
    private IGlossaryDao glossaryDao;

    @Override
    public List<GlossaryTermEntity> list(String namespace, String locale) {
        return glossaryDao.selectList(namespace, locale).stream().map(this::toEntity).toList();
    }

    @Override
    public Optional<GlossaryTermEntity> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(glossaryDao.selectById(id)).map(this::toEntity);
    }

    @Override
    public long save(GlossaryTermEntity e) {
        GlossaryTermPO po = toPO(e);
        if (e.getId() == null) {
            glossaryDao.insert(po);
            return po.getId();
        }
        glossaryDao.update(po);
        return e.getId();
    }

    @Override
    public void delete(Long id) {
        if (id != null) {
            glossaryDao.delete(id);
        }
    }

    private GlossaryTermPO toPO(GlossaryTermEntity e) {
        return GlossaryTermPO.builder()
                .id(e.getId()).namespace(e.getNamespace()).sourceTerm(e.getSourceTerm())
                .locale(e.getLocale()).targetTerm(e.getTargetTerm())
                .preferred(Boolean.FALSE.equals(e.getPreferred()) ? 0 : 1)
                .description(e.getDescription()).createdBy(e.getCreatedBy()).createTime(e.getCreateTime())
                .updatedBy(e.getUpdatedBy()).updateTime(e.getUpdateTime()).build();
    }

    private GlossaryTermEntity toEntity(GlossaryTermPO p) {
        return GlossaryTermEntity.builder()
                .id(p.getId()).namespace(p.getNamespace()).sourceTerm(p.getSourceTerm())
                .locale(p.getLocale()).targetTerm(p.getTargetTerm())
                .preferred(p.getPreferred() == null || p.getPreferred() == 1)
                .description(p.getDescription()).createdBy(p.getCreatedBy()).createTime(p.getCreateTime())
                .updatedBy(p.getUpdatedBy()).updateTime(p.getUpdateTime()).build();
    }
}
