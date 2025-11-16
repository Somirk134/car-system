package com.car.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维修记录实体类
 *
 * @author Car System
 */
@Data
@TableName("repair_record")
public class RepairRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 维修记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 车辆ID
     */
    private Long vehicleId;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 故障描述
     */
    private String faultDescription;

    /**
     * 维修方案
     */
    private String repairPlan;

    /**
     * 维修项目
     */
    private String repairItems;

    /**
     * 开始维修时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 完成维修时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 状态：pending-待维修，repairing-维修中，completed-已完成
     */
    private String status;

    /**
     * 维修费用
     */
    private BigDecimal cost;

    /**
     * 维修人员
     */
    private String operator;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 车牌号（非数据库字段）
     */
    @TableField(exist = false)
    private String plateNumber;

    /**
     * 客户姓名（非数据库字段）
     */
    @TableField(exist = false)
    private String customerName;
}

