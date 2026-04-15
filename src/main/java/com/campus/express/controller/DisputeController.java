package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.domain.dto.ext.DisputeArbitrateRequest;
import com.campus.express.domain.dto.ext.DisputeSubmitRequest;
import com.campus.express.domain.vo.ext.DisputeDetailVO;
import com.campus.express.domain.vo.ext.DisputeVO;
import com.campus.express.service.ExtBizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class DisputeController {
    private final ExtBizService extBizService;

    /**
     * 用户提交纠纷申诉。
     */
    @PostMapping("/api/dispute/submit")
    public Result<Void> submit(@RequestHeader("Authorization") String authorization,
                               @Valid @RequestBody DisputeSubmitRequest request) {
        extBizService.submitDispute(authorization, request);
        return Result.ok(null);
    }

    /**
     * 查询纠纷详情。
     */
    @GetMapping("/api/dispute/detail")
    public Result<DisputeDetailVO> detail(@RequestHeader("Authorization") String authorization,
                                          @RequestParam Long disputeId) {
        return Result.ok(extBizService.disputeDetail(authorization, disputeId));
    }

    /**
     * 分页查询当前用户纠纷记录。
     */
    @GetMapping("/api/dispute/my")
    public Result<PageResult<DisputeVO>> my(@RequestHeader("Authorization") String authorization,
                                            @RequestParam(required = false) Integer pageNum,
                                            @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.myDisputes(authorization, pageNum, pageSize));
    }

    /**
     * 管理员分页查询纠纷列表。
     */
    @GetMapping("/api/admin/dispute/list")
    public Result<PageResult<DisputeVO>> adminList(@RequestHeader("Authorization") String authorization,
                                                   @RequestParam(required = false) Integer status,
                                                   @RequestParam(required = false) Integer pageNum,
                                                   @RequestParam(required = false) Integer pageSize) {
        return Result.ok(extBizService.disputeList(authorization, status, pageNum, pageSize));
    }

    /**
     * 管理员查询纠纷详情。
     */
    @GetMapping("/api/admin/dispute/detail")
    public Result<DisputeDetailVO> adminDetail(@RequestHeader("Authorization") String authorization,
                                               @RequestParam Long disputeId) {
        return Result.ok(extBizService.disputeDetail(authorization, disputeId));
    }

    /**
     * 管理员提交仲裁结果。
     */
    @PutMapping("/api/admin/dispute/arbitrate")
    public Result<Void> arbitrate(@RequestHeader("Authorization") String authorization,
                                  @Valid @RequestBody DisputeArbitrateRequest request) {
        extBizService.arbitrate(authorization, request);
        return Result.ok(null);
    }
}
