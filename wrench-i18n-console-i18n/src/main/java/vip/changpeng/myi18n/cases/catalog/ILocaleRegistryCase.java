package vip.changpeng.myi18n.cases.catalog;

import vip.changpeng.myi18n.api.dto.admin.LocaleResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.LocaleSaveRequestDTO;

import java.util.List;

public interface ILocaleRegistryCase {

    List<LocaleResponseDTO> list();

    LocaleResponseDTO save(LocaleSaveRequestDTO request, String operator);
}
