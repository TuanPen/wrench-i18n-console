package vip.changpeng.myi18n.cases.release;

import vip.changpeng.myi18n.api.dto.admin.ReleaseScopeDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseScopeSaveRequestDTO;

import java.util.List;

/** 发布作用域管理 */
public interface IScopeCase {

    List<ReleaseScopeDTO> list();

    ReleaseScopeDTO save(ReleaseScopeSaveRequestDTO request, String operator);

    void delete(String scope, String operator);
}
