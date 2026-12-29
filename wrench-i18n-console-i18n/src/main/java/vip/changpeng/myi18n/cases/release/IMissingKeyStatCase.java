package vip.changpeng.myi18n.cases.release;

import vip.changpeng.myi18n.api.dto.admin.MissingKeyStatDTO;
import vip.changpeng.myi18n.api.dto.inner.MissingKeyReportDTO;

import java.util.List;

public interface IMissingKeyStatCase {

    void report(List<MissingKeyReportDTO> items);

    List<MissingKeyStatDTO> list(String namespace, int limit);
}
