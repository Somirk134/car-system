package com.car.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.car.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户Mapper接口
 *
 * @author Car System
 */
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
}

