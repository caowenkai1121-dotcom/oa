package com.oa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.entity.OaMeetingRoom;
import com.oa.entity.OaMeetingRoomBooking;
import com.oa.mapper.OaMeetingRoomMapper;
import com.oa.mapper.OaMeetingRoomBookingMapper;
import com.oa.security.LoginUser;
import com.oa.utils.RequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会议室管理控制器
 */
@RestController
@RequestMapping("/meeting-room")
public class OaMeetingRoomController {

    @Autowired
    private OaMeetingRoomMapper roomMapper;

    @Autowired
    private OaMeetingRoomBookingMapper bookingMapper;

    // ==================== 会议室管理 ====================

    @GetMapping("/list")
    public Result<List<OaMeetingRoom>> getRoomList() {
        LambdaQueryWrapper<OaMeetingRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaMeetingRoom::getStatus, 1);
        wrapper.orderByAsc(OaMeetingRoom::getId);
        return Result.success(roomMapper.selectList(wrapper));
    }

    @GetMapping("/page")
    public Result<Page<OaMeetingRoom>> getRoomPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        Page<OaMeetingRoom> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaMeetingRoom> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(OaMeetingRoom::getRoomName, keyword);
        }
        wrapper.orderByAsc(OaMeetingRoom::getId);
        return Result.success(roomMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    public Result<OaMeetingRoom> getRoomDetail(@PathVariable Long id) {
        return Result.success(roomMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> createRoom(@RequestBody OaMeetingRoom room) {
        room.setStatus(1);
        roomMapper.insert(room);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateRoom(@RequestBody OaMeetingRoom room) {
        roomMapper.updateById(room);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@PathVariable Long id) {
        roomMapper.deleteById(id);
        return Result.success();
    }

    @PutMapping("/status/{id}")
    public Result<Void> updateRoomStatus(@PathVariable Long id, @RequestParam Integer status) {
        OaMeetingRoom room = roomMapper.selectById(id);
        if (room != null) {
            room.setStatus(status);
            roomMapper.updateById(room);
        }
        return Result.success();
    }

    // ==================== 预约管理 ====================

    @GetMapping("/booking/list")
    public Result<List<OaMeetingRoomBooking>> getBookingList(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String date) {
        LambdaQueryWrapper<OaMeetingRoomBooking> wrapper = new LambdaQueryWrapper<>();
        if (roomId != null) {
            wrapper.eq(OaMeetingRoomBooking::getRoomId, roomId);
        }
        if (date != null && !date.isEmpty()) {
            // 查询某一天的预约
            wrapper.ge(OaMeetingRoomBooking::getStartTime, date + " 00:00:00");
            wrapper.lt(OaMeetingRoomBooking::getStartTime, date + " 23:59:59");
        }
        wrapper.orderByAsc(OaMeetingRoomBooking::getStartTime);
        return Result.success(bookingMapper.selectList(wrapper));
    }

    @GetMapping("/booking/my")
    public Result<Page<OaMeetingRoomBooking>> getMyBookings(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        Page<OaMeetingRoomBooking> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaMeetingRoomBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaMeetingRoomBooking::getUserId, loginUser.getUserId());
        wrapper.orderByDesc(OaMeetingRoomBooking::getCreateTime);
        return Result.success(bookingMapper.selectPage(page, wrapper));
    }

    @PostMapping("/booking")
    public Result<Void> createBooking(@RequestBody OaMeetingRoomBooking booking) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        booking.setUserId(loginUser.getUserId());
        booking.setUserName(loginUser.getRealName());
        booking.setStatus(1); // 直接确认

        // 获取会议室名称
        OaMeetingRoom room = roomMapper.selectById(booking.getRoomId());
        if (room != null) {
            booking.setRoomName(room.getRoomName());
        }

        // 检查时间冲突
        LambdaQueryWrapper<OaMeetingRoomBooking> conflictWrapper = new LambdaQueryWrapper<>();
        conflictWrapper.eq(OaMeetingRoomBooking::getRoomId, booking.getRoomId());
        conflictWrapper.ne(OaMeetingRoomBooking::getStatus, 2); // 排除已取消
        conflictWrapper.and(w -> w
                .le(OaMeetingRoomBooking::getStartTime, booking.getStartTime())
                .ge(OaMeetingRoomBooking::getEndTime, booking.getStartTime())
                .or()
                .le(OaMeetingRoomBooking::getStartTime, booking.getEndTime())
                .ge(OaMeetingRoomBooking::getEndTime, booking.getEndTime())
                .or()
                .ge(OaMeetingRoomBooking::getStartTime, booking.getStartTime())
                .le(OaMeetingRoomBooking::getEndTime, booking.getEndTime())
        );
        if (bookingMapper.selectCount(conflictWrapper) > 0) {
            return Result.error("该时间段已被预约");
        }

        bookingMapper.insert(booking);
        return Result.success();
    }

    @PutMapping("/booking/cancel/{id}")
    public Result<Void> cancelBooking(@PathVariable Long id, @RequestParam(required = false) String reason) {
        OaMeetingRoomBooking booking = bookingMapper.selectById(id);
        if (booking != null) {
            booking.setStatus(2);
            booking.setCancelReason(reason);
            bookingMapper.updateById(booking);
        }
        return Result.success();
    }

    @DeleteMapping("/booking/{id}")
    public Result<Void> deleteBooking(@PathVariable Long id) {
        bookingMapper.deleteById(id);
        return Result.success();
    }
}
