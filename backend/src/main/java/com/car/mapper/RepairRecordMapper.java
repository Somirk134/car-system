package com.car.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.car.entity.RepairRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 维修记录Mapper接口
 *
 * @author Car System
 */
@Mapper
public interface RepairRecordMapper extends BaseMapper<RepairRecord> {

    /**
     * 分页查询维修记录（带车辆和客户信息）
     */
    IPage<RepairRecord> selectRecordPageWithDetails(
            Page<RepairRecord> page,
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime
    );

    /**
     * 查询月度维修统计
     */
    List<Map<String, Object>> selectMonthlyStatistics(@Param("months") Integer months);
}

