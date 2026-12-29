package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 发布校验报告 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationReportDTO {

    private Boolean passed;
    private List<String> errors;
    private List<String> warnings;
}
