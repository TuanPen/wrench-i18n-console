package vip.changpeng.myi18n.domain.policy.service.mapping;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.policy.adapter.repository.IMappingSetRepository;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.service.IMappingService;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MappingServiceImpl implements IMappingService {

    @Resource
    private IMappingSetRepository mappingSetRepository;

    @Override
    public List<MappingSetAggregate> list() {
        return mappingSetRepository.listAll();
    }

    @Override
    public MappingSetAggregate save(MappingSetAggregate aggregate, String operator) {
        aggregate.normalizeAndValidate();
        String op = operator == null || operator.isBlank() ? "admin" : operator.trim();
        aggregate.setUpdatedBy(op);
        aggregate.setUpdateTime(LocalDateTime.now());
        mappingSetRepository.save(aggregate);
        return mappingSetRepository.findById(aggregate.getId()).orElse(aggregate);
    }

    @Override
    public void delete(String id) {
        mappingSetRepository.findById(id)
                .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND, "mapping set not found: " + id));
        mappingSetRepository.delete(id);
    }
}
