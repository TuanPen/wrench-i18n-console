package vip.changpeng.myi18n.domain.collab.adapter.port;

import java.util.List;

/** 机翻端口：返回与入参一一对应的译文，结果必须经人工审校后才能发布 */
public interface IMachineTranslationPort {
    List<String> translate(String sourceLocale, String targetLocale, List<String> texts);
}
