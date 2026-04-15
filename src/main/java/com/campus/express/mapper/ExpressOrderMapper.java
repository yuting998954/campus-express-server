package com.campus.express.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.express.domain.entity.ExpressOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ExpressOrderMapper extends BaseMapper<ExpressOrder> {

    IPage<ExpressOrder> selectAdminOrderPage(
            Page<ExpressOrder> page,
            @Param("status") Integer status,
            @Param("publisherId") Long publisherId,
            @Param("runnerId") Long runnerId,
            @Param("keyword") String keyword
    );

    Long countAdminOrders(
            @Param("status") Integer status,
            @Param("publisherId") Long publisherId,
            @Param("runnerId") Long runnerId,
            @Param("keyword") String keyword
    );
}
