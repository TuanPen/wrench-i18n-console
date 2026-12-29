package vip.changpeng.myi18n.cases.release;

import vip.changpeng.myi18n.api.dto.inner.SimulateRequestDTO;
import vip.changpeng.myi18n.api.dto.inner.SimulateResultDTO;
import vip.changpeng.myi18n.api.dto.admin.SimulateSampleDTO;

import java.util.List;

/**
 * 转换模拟：调用数据面同一转换管线并返回诊断信息；调试样例持久化在控制面。
 */
public interface ISimulateCase {

    SimulateResultDTO simulate(SimulateRequestDTO request);

    List<SimulateSampleDTO> listSamples();

    SimulateSampleDTO saveSample(SimulateSampleDTO sample, String operator);

    void deleteSample(Long id);
}
