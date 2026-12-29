package vip.changpeng.myi18n.cases.catalog;

import vip.changpeng.myi18n.api.dto.admin.NamespaceResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.NamespaceSaveRequestDTO;

import java.util.List;

public interface INamespaceCase {

    List<NamespaceResponseDTO> list();

    NamespaceResponseDTO create(NamespaceSaveRequestDTO request);

    NamespaceResponseDTO save(NamespaceSaveRequestDTO request);
}
