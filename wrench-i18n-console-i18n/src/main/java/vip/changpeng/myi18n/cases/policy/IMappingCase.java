package vip.changpeng.myi18n.cases.policy;

import vip.changpeng.myi18n.api.dto.admin.MappingSetResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.MappingSetSaveRequestDTO;

import java.util.List;

public interface IMappingCase {

    List<MappingSetResponseDTO> list();

    MappingSetResponseDTO save(MappingSetSaveRequestDTO request, String operator);

    void delete(String id);
}
