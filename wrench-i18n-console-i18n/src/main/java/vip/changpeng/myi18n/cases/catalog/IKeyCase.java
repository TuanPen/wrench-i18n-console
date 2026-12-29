package vip.changpeng.myi18n.cases.catalog;

import vip.changpeng.myi18n.api.dto.admin.KeyBatchResultDTO;
import vip.changpeng.myi18n.api.dto.admin.KeyImportResultDTO;
import vip.changpeng.myi18n.api.dto.admin.KeyResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.KeySaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationUpsertRequestDTO;

import java.util.List;

public interface IKeyCase {

    List<KeyResponseDTO> list(String namespace);

    KeyResponseDTO get(Long id);

    KeyResponseDTO save(KeySaveRequestDTO request, String operator);

    KeyResponseDTO upsertTranslation(Long keyId, String locale, TranslationUpsertRequestDTO request, String operator);

    KeyResponseDTO review(Long keyId, String locale, String operator);

    KeyResponseDTO deprecate(Long keyId, String operator);

    KeyImportResultDTO importKeys(List<KeySaveRequestDTO> keys, boolean overwrite, String operator);

    KeyBatchResultDTO batchReview(List<Long> ids, String locale, String operator);

    KeyBatchResultDTO batchDeprecate(List<Long> ids, String operator);

    KeyBatchResultDTO copyTranslations(List<Long> ids, String fromLocale, String toLocale, String operator);
}
