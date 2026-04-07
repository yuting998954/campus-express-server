package com.campus.express.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.express.domain.entity.ExpressOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExpressOrderMapper extends BaseMapper<ExpressOrder> {
}
