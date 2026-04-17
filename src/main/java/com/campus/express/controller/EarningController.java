package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.domain.vo.ext.EarningStatisticsVO;
import com.campus.express.domain.vo.ext.EarningVO;
import com.campus.express.service.ExtBizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/earning")
@RequiredArgsConstructor
public class EarningController {
    private final ExtBizService extBizService;

    /**
     * 查询代取员收益列表（分页）。
     */
    @GetMapping("/list")
    public Result<PageResult<EarningVO>> list(@RequestHeader("Authorization") String authorization,
                                              @RequestParam(required = false) Integer pageNum,
                                              @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.earningList(authorization, pageNum, pageSize));
    }

    /**
     * 获取收益统计（总收入、今日收入、笔数）。
     */
    @GetMapping("/statistics")
    public Result<EarningStatisticsVO> statistics(@RequestHeader("Authorization") String authorization) {
        return Result.ok(extBizService.earningStatistics(authorization));
    }
}
