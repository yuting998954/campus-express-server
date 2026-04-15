package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.domain.dto.ext.EvalSubmitRequest;
import com.campus.express.domain.vo.ext.EvalStatisticsVO;
import com.campus.express.domain.vo.ext.EvalVO;
import com.campus.express.service.ExtBizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/eval")
@RequiredArgsConstructor
public class EvalController {
    private final ExtBizService extBizService;

    /**
     * 提交订单评价。
     */
    @PostMapping("/submit")
    public Result<Void> submit(@RequestHeader("Authorization") String authorization,
                               @Valid @RequestBody EvalSubmitRequest request) {
        extBizService.submitEval(authorization, request);
        return Result.ok(null);
    }

    /**
     * 分页查询评价列表。
     */
    @GetMapping("")
    public Result<PageResult<EvalVO>> list(@RequestHeader("Authorization") String authorization,
                                           @RequestParam(required = false) Long userId,
                                           @RequestParam(required = false) Integer pageNum,
                                           @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.evalList(authorization, userId, pageNum, pageSize));
    }

    /**
     * 查询评价统计信息。
     */
    @GetMapping("/statistics")
    public Result<EvalStatisticsVO> statistics(@RequestHeader("Authorization") String authorization,
                                               @RequestParam(required = false) Long userId) {
        return Result.ok(extBizService.evalStatistics(authorization, userId));
    }
}
