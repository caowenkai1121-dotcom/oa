package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.OaApplication;
import com.oa.entity.OaMeetingRoom;
import com.oa.entity.OaMeetingRoomBooking;
import com.oa.mapper.OaMeetingRoomMapper;
import com.oa.mapper.OaMeetingRoomBookingMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 会议室服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class MeetingRoomServiceTest {

    @Autowired
    private OaMeetingRoomMapper roomMapper;

    @Autowired
    private OaMeetingRoomBookingMapper bookingMapper;

    @Test
    @DisplayName("测试创建会议室")
    void testCreateMeetingRoom() {
        OaMeetingRoom room = new OaMeetingRoom();
        room.setRoomName("测试会议室");
        room.setRoomCode("TEST-001");
        room.setLocation("测试楼1层");
        room.setCapacity(10);
        room.setFacilities("[\"投影仪\",\"白板\"]");
        room.setStatus(1);

        int result = roomMapper.insert(room);
        assertEquals(1, result, "Insert should return 1");
        assertNotNull(room.getId(), "ID should be generated");

        // 查询验证
        OaMeetingRoom saved = roomMapper.selectById(room.getId());
        assertNotNull(saved, "Room should be saved");
        assertEquals("测试会议室", saved.getRoomName(), "Room name should match");
        assertEquals(10, saved.getCapacity(), "Capacity should match");
    }

    @Test
    @DisplayName("测试更新会议室状态")
    void testUpdateRoomStatus() {
        // 创建会议室
        OaMeetingRoom room = new OaMeetingRoom();
        room.setRoomName("状态测试会议室");
        room.setCapacity(5);
        room.setStatus(1);
        roomMapper.insert(room);

        // 更新状态
        room.setStatus(0); // 禁用
        int result = roomMapper.updateById(room);
        assertEquals(1, result, "Update should return 1");

        // 验证
        OaMeetingRoom updated = roomMapper.selectById(room.getId());
        assertEquals(0, updated.getStatus(), "Status should be disabled");
    }

    @Test
    @DisplayName("测试创建会议室预约")
    void testCreateBooking() {
        // 先创建会议室
        OaMeetingRoom room = new OaMeetingRoom();
        room.setRoomName("预约测试会议室");
        room.setCapacity(8);
        room.setStatus(1);
        roomMapper.insert(room);

        // 创建预约
        OaMeetingRoomBooking booking = new OaMeetingRoomBooking();
        booking.setRoomId(room.getId());
        booking.setRoomName(room.getRoomName());
        booking.setUserId(1L);
        booking.setUserName("测试用户");
        booking.setTitle("测试会议");
        booking.setStartTime(LocalDateTime.now().plusHours(1));
        booking.setEndTime(LocalDateTime.now().plusHours(2));
        booking.setAttendeeCount(5);
        booking.setStatus(1); // 已确认

        int result = bookingMapper.insert(booking);
        assertEquals(1, result, "Insert should return 1");

        // 查询验证
        OaMeetingRoomBooking saved = bookingMapper.selectById(booking.getId());
        assertNotNull(saved, "Booking should be saved");
        assertEquals("测试会议", saved.getTitle(), "Title should match");
        assertEquals(5, saved.getAttendeeCount(), "Attendee count should match");
    }

    @Test
    @DisplayName("测试取消预约")
    void testCancelBooking() {
        // 创建会议室
        OaMeetingRoom room = new OaMeetingRoom();
        room.setRoomName("取消测试会议室");
        room.setCapacity(6);
        room.setStatus(1);
        roomMapper.insert(room);

        // 创建预约
        OaMeetingRoomBooking booking = new OaMeetingRoomBooking();
        booking.setRoomId(room.getId());
        booking.setRoomName(room.getRoomName());
        booking.setUserId(1L);
        booking.setUserName("测试用户");
        booking.setTitle("待取消会议");
        booking.setStartTime(LocalDateTime.now().plusDays(1));
        booking.setEndTime(LocalDateTime.now().plusDays(1).plusHours(1));
        booking.setStatus(1);
        bookingMapper.insert(booking);

        // 取消预约
        booking.setStatus(2); // 已取消
        booking.setCancelReason("测试取消");
        int result = bookingMapper.updateById(booking);
        assertEquals(1, result, "Update should return 1");

        // 验证
        OaMeetingRoomBooking updated = bookingMapper.selectById(booking.getId());
        assertEquals(2, updated.getStatus(), "Status should be cancelled");
        assertEquals("测试取消", updated.getCancelReason(), "Reason should match");
    }

    @Test
    @DisplayName("测试查询会议室预约列表")
    void testQueryBookingList() {
        // 创建会议室
        OaMeetingRoom room = new OaMeetingRoom();
        room.setRoomName("查询测试会议室");
        room.setCapacity(4);
        room.setStatus(1);
        roomMapper.insert(room);

        // 创建多个预约
        for (int i = 1; i <= 3; i++) {
            OaMeetingRoomBooking booking = new OaMeetingRoomBooking();
            booking.setRoomId(room.getId());
            booking.setRoomName(room.getRoomName());
            booking.setUserId(1L);
            booking.setUserName("测试用户" + i);
            booking.setTitle("会议" + i);
            booking.setStartTime(LocalDateTime.now().plusDays(i));
            booking.setEndTime(LocalDateTime.now().plusDays(i).plusHours(1));
            booking.setStatus(1);
            bookingMapper.insert(booking);
        }

        // 查询预约列表
        LambdaQueryWrapper<OaMeetingRoomBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaMeetingRoomBooking::getRoomId, room.getId());
        wrapper.orderByAsc(OaMeetingRoomBooking::getStartTime);
        java.util.List<OaMeetingRoomBooking> bookings = bookingMapper.selectList(wrapper);

        assertEquals(3, bookings.size(), "Should have 3 bookings");
        assertEquals("会议1", bookings.get(0).getTitle(), "First booking should be 会议1");
    }

    @Test
    @DisplayName("测试删除会议室")
    void testDeleteRoom() {
        // 创建会议室
        OaMeetingRoom room = new OaMeetingRoom();
        room.setRoomName("待删除会议室");
        room.setCapacity(3);
        room.setStatus(1);
        roomMapper.insert(room);

        Long id = room.getId();
        assertNotNull(id, "ID should be generated");

        // 删除
        int result = roomMapper.deleteById(id);
        assertEquals(1, result, "Delete should return 1");

        // 验证删除
        OaMeetingRoom deleted = roomMapper.selectById(id);
        assertNull(deleted, "Room should be deleted");
    }
}
