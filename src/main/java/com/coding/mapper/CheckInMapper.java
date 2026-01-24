package com.coding.mapper;

import com.coding.entity.CheckIn;
import tk.mybatis.mapper.common.Mapper;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * 入住记录表 Mapper 接口
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Repository
public interface CheckInMapper extends Mapper<CheckIn> {

}
