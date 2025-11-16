package com.car.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 统计数据VO
 *
 * @author Car System
 */
@Data
@Schema(description = "统计数据")
public class StatisticsVO {

    @Schema(description = "车辆总数")
    private Long totalVehicles;

    @Schema(description = "客户总数")
    private Long totalCustomers;

    @Schema(description = "本月保养数量")
    private Long monthMaintenanceCount;

    @Schema(description = "本月维修数量")
    private Long monthRepairCount;

    @Schema(description = "本月保养费用")
    private BigDecimal monthMaintenanceCost;

    @Schema(description = "本月维修费用")
    private BigDecimal monthRepairCost;

    @Schema(description = "月度保养趋势数据")
    private List<Map<String, Object>> maintenanceTrend;

    @Schema(description = "月度维修趋势数据")
    private List<Map<String, Object>> repairTrend;

    @Schema(description = "费用分布数据")
    private List<Map<String, Object>> costDistribution;
}

