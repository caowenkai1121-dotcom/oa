package com.oa.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 离职申请VO
 */
@Data
public class HrResignApplyVO {
    private Long id;

    private Long applicantId;

    private String applicantName;

    private Long deptId;

    private String deptName;

    private Long positionId;

    private String positionName;

    private LocalDate entryDate;

    private Integer resignType;

    private String resignTypeText;

    private String resignReason;

    private LocalDate expectedLeaveDate;

    private LocalDate actualLeaveDate;

    private String workHandover;

    private String attachment;

    private Long flowId;

    private Integer status;

    private String statusText;

    private Long leaderId;

    private String leaderName;

    private String leaderOpinion;

    private LocalDateTime leaderTime;

    private Integer handoverStatus;

    private String handoverStatusText;

    private Long handoverConfirmId;

    private String handoverConfirmName;

    private LocalDateTime handoverConfirmTime;

    private Integer financeStatus;

    private String financeStatusText;

    private Long financeId;

    private String financeName;

    private String financeOpinion;

    private LocalDateTime financeTime;

    private Long hrId;

    private String hrName;

    private String hrOpinion;

    private LocalDateTime hrTime;

    private Integer accountDisabled;

    private Long recordId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /**
     * 交接清单
     */
    private List<HandoverItemVO> handoverItems;

    /**
     * 资产归还列表
     */
    private List<AssetReturnVO> assetReturns;

    /**
     * 交接项VO
     */
    @Data
    public static class HandoverItemVO {
        private Long id;
        private Integer itemType;
        private String itemTypeText;
        private String itemName;
        private String itemContent;
        private Long receiverId;
        private String receiverName;
        private Integer status;
        private String statusText;
        private String remark;
        private LocalDateTime completeTime;
    }

    /**
     * 资产归还VO
     */
    @Data
    public static class AssetReturnVO {
        private Long id;
        private Long assetId;
        private String assetName;
        private String assetCode;
        private LocalDateTime receiveTime;
        private Integer returnStatus;
        private String returnStatusText;
        private LocalDateTime returnTime;
        private Long receiverId;
        private String receiverName;
        private String remark;
    }
}
