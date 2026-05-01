package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.MeetingDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaMeetingService;
import com.oa.utils.RequestUtils;
import com.oa.vo.MeetingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 会议控制器
 */
@RestController
@RequestMapping("/meeting")
public class OaMeetingController {

    @Autowired
    private OaMeetingService meetingService;

    /**
     * 创建会议
     */
    @PostMapping
    public Result<MeetingVO> create(@Valid @RequestBody MeetingDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        MeetingVO vo = meetingService.create(user.getUserId(), dto);
        return Result.success("创建成功", vo);
    }

    /**
     * 更新会议
     */
    @PutMapping
    public Result<MeetingVO> update(@Valid @RequestBody MeetingDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        MeetingVO vo = meetingService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除会议
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        meetingService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取会议详情
     */
    @GetMapping("/{id}")
    public Result<MeetingVO> getById(@PathVariable Long id) {
        MeetingVO vo = meetingService.getById(id);
        return Result.success(vo);
    }

    /**
     * 获取我组织的会议
     */
    @GetMapping("/organized")
    public Result<Page<MeetingVO>> getMyOrganized(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<MeetingVO> page = meetingService.getMyOrganized(user.getUserId(), pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 获取我参与的会议
     */
    @GetMapping("/attending")
    public Result<Page<MeetingVO>> getMyAttending(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<MeetingVO> page = meetingService.getMyAttending(user.getUserId(), pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 确认参会
     */
    @PostMapping("/confirm/{meetingId}")
    public Result<?> confirmAttendance(@PathVariable Long meetingId, @RequestParam Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        meetingService.confirmAttendance(user.getUserId(), meetingId, status);
        return Result.success(status == 1 ? "已确认参加" : "已拒绝");
    }

    /**
     * 更新会议状态
     */
    @PutMapping("/status/{id}")
    public Result<MeetingVO> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        MeetingVO vo = meetingService.updateStatus(user.getUserId(), id, status);
        return Result.success("状态更新成功", vo);
    }

    /**
     * 保存会议纪要
     */
    @PostMapping("/minutes/{id}")
    public Result<MeetingVO> saveMinutes(@PathVariable Long id, @RequestBody String minutes) {
        LoginUser user = RequestUtils.getLoginUser();
        MeetingVO vo = meetingService.saveMinutes(user.getUserId(), id, minutes);
        return Result.success("纪要保存成功", vo);
    }
}
