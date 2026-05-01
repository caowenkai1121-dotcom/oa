package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.TrainingDTO;
import com.oa.entity.OaTraining;
import com.oa.entity.OaTrainingParticipant;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaTrainingMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaTrainingService;
import com.oa.vo.TrainingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 培训服务实现
 */
@Service
public class OaTrainingServiceImpl implements OaTrainingService {

    @Autowired
    private OaTrainingMapper trainingMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    @Transactional
    public TrainingVO create(Long userId, TrainingDTO dto) {
        SysUser user = userMapper.selectById(userId);

        OaTraining training = new OaTraining();
        training.setTitle(dto.getTitle());
        training.setContent(dto.getContent());
        training.setLecturer(dto.getLecturer());
        training.setLocation(dto.getLocation());
        training.setStartTime(dto.getStartTime());
        training.setEndTime(dto.getEndTime());
        training.setAttachments(dto.getAttachments());
        training.setStatus(0);
        training.setCreateBy(userId);
        trainingMapper.insert(training);

        // 添加参训人员
        if (dto.getParticipantIds() != null && !dto.getParticipantIds().isEmpty()) {
            for (Long participantId : dto.getParticipantIds()) {
                SysUser participant = userMapper.selectById(participantId);
                if (participant != null) {
                    OaTrainingParticipant p = new OaTrainingParticipant();
                    p.setTrainingId(training.getId());
                    p.setUserId(participantId);
                    p.setUserName(participant.getRealName());
                    p.setSignStatus(0);
                    trainingMapper.insertParticipant(p);
                }
            }
        }

        return convertToVO(training);
    }

    @Override
    @Transactional
    public TrainingVO update(Long userId, TrainingDTO dto) {
        OaTraining training = trainingMapper.selectById(dto.getId());
        if (training == null) {
            throw new BusinessException("培训不存在");
        }

        training.setTitle(dto.getTitle());
        training.setContent(dto.getContent());
        training.setLecturer(dto.getLecturer());
        training.setLocation(dto.getLocation());
        training.setStartTime(dto.getStartTime());
        training.setEndTime(dto.getEndTime());
        training.setAttachments(dto.getAttachments());
        trainingMapper.updateById(training);

        return convertToVO(training);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaTraining training = trainingMapper.selectById(id);
        if (training == null) {
            throw new BusinessException("培训不存在");
        }
        trainingMapper.deleteById(id);
    }

    @Override
    public TrainingVO getById(Long id) {
        OaTraining training = trainingMapper.selectById(id);
        return training != null ? convertToVO(training) : null;
    }

    @Override
    public Page<TrainingVO> getPage(Integer pageNum, Integer pageSize, Integer status) {
        Page<OaTraining> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaTraining> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OaTraining::getStatus, status);
        }
        wrapper.orderByDesc(OaTraining::getCreateTime);
        Page<OaTraining> result = trainingMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Page<TrainingVO> getMyTraining(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<OaTraining> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaTraining> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("id IN (SELECT training_id FROM oa_training_participant WHERE user_id = {0})", userId);
        if (status != null) {
            wrapper.eq(OaTraining::getStatus, status);
        }
        wrapper.orderByDesc(OaTraining::getCreateTime);
        Page<OaTraining> result = trainingMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public void sign(Long userId, Long trainingId) {
        OaTraining training = trainingMapper.selectById(trainingId);
        if (training == null) {
            throw new BusinessException("培训不存在");
        }
        if (training.getStatus() != 1) {
            throw new BusinessException("培训未开始或已结束，无法签到");
        }

        OaTrainingParticipant participant = trainingMapper.selectParticipant(trainingId, userId);
        if (participant == null) {
            throw new BusinessException("您不是此培训的参训人员");
        }
        if (participant.getSignStatus() == 1) {
            throw new BusinessException("已签到，请勿重复签到");
        }

        participant.setSignStatus(1);
        participant.setSignTime(LocalDateTime.now());
        trainingMapper.updateParticipant(participant);
    }

    @Override
    public TrainingVO updateStatus(Long userId, Long id, Integer status) {
        OaTraining training = trainingMapper.selectById(id);
        if (training == null) {
            throw new BusinessException("培训不存在");
        }
        training.setStatus(status);
        trainingMapper.updateById(training);
        return convertToVO(training);
    }

    private Page<TrainingVO> convertPage(Page<OaTraining> page) {
        Page<TrainingVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private TrainingVO convertToVO(OaTraining training) {
        TrainingVO vo = new TrainingVO();
        vo.setId(training.getId());
        vo.setTitle(training.getTitle());
        vo.setContent(training.getContent());
        vo.setLecturer(training.getLecturer());
        vo.setLocation(training.getLocation());
        vo.setStartTime(training.getStartTime());
        vo.setEndTime(training.getEndTime());
        vo.setStatus(training.getStatus());
        vo.setStatusText(getStatusText(training.getStatus()));
        vo.setAttachments(training.getAttachments());
        vo.setCreateBy(training.getCreateBy());
        vo.setCreateTime(training.getCreateTime());

        // 获取创建人姓名
        if (training.getCreateBy() != null) {
            SysUser creator = userMapper.selectById(training.getCreateBy());
            if (creator != null) {
                vo.setCreateByName(creator.getRealName());
            }
        }

        // 获取参训人员
        List<OaTrainingParticipant> participants = trainingMapper.selectParticipantsByTrainingId(training.getId());
        List<TrainingVO.ParticipantVO> participantVOs = new ArrayList<>();
        for (OaTrainingParticipant p : participants) {
            TrainingVO.ParticipantVO pvo = new TrainingVO.ParticipantVO();
            pvo.setId(p.getId());
            pvo.setUserId(p.getUserId());
            pvo.setUserName(p.getUserName());
            pvo.setSignStatus(p.getSignStatus());
            pvo.setSignStatusText(p.getSignStatus() == 1 ? "已签到" : "未签到");
            pvo.setSignTime(p.getSignTime());
            participantVOs.add(pvo);
        }
        vo.setParticipants(participantVOs);

        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "待开始";
        switch (status) {
            case 0: return "待开始";
            case 1: return "进行中";
            case 2: return "已结束";
            case 3: return "已取消";
            default: return "待开始";
        }
    }
}
