package vip.changpeng.myi18n.domain.catalog.model.entity;

import lombok.Data;
import vip.changpeng.myi18n.domain.shared.model.valobj.PlaceholderSignatureVO;

import java.util.ArrayList;
import java.util.List;

@Data
public class KeyValidateBackEntity {

    private PlaceholderSignatureVO signature = PlaceholderSignatureVO.empty();
    private final List<String> warnings = new ArrayList<>();

    public void addWarning(String warning) {
        warnings.add(warning);
    }
}
