package vip.changpeng.myi18n.domain.release.service.validate;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.domain.release.service.IReleaseValidateService;
import vip.changpeng.myi18n.domain.release.service.factory.ReleaseGateFilterFactory;
import vip.changpeng.myi18n.domain.release.service.filter.IReleaseGateFilter;
import vip.changpeng.myi18n.types.exception.AppException;

@Service
public class ReleaseValidateServiceImpl implements IReleaseValidateService {

    @Resource
    private ReleaseGateFilterFactory filterFactory;

    @Override
    public ReleaseValidateBackEntity validate(ReleaseValidateCommandEntity command) {
        ReleaseValidateBackEntity back = new ReleaseValidateBackEntity();
        for (IReleaseGateFilter filter : filterFactory.chain()) {
            try {
                filter.doFilter(command, back);
            } catch (AppException e) {
                back.addError(e.getMessage());
            } catch (RuntimeException e) {
                back.addError("validation error: " + e.getMessage());
            }
        }
        return back;
    }
}
