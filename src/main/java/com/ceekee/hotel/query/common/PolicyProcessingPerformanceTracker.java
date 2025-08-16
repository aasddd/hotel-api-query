package com.ceekee.hotel.query.common;

import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.utils.LogUtils;
import org.slf4j.Logger;


/**
 * 政策处理性能跟踪器
 * 改写说明：将C#的PerformanceTracker转换为Java实现
 */
public class PolicyProcessingPerformanceTracker {


    private long startTime;
    private final String guid;
    private final GetRoomListReqDto request;
    private StringBuilder timeMonitor = new StringBuilder();
    private long timeElapsed = 0;

    public PolicyProcessingPerformanceTracker(String guid, GetRoomListReqDto request) {
        this.startTime = System.currentTimeMillis();
        this.guid = guid;
        this.request = request;
    }

    public void startOperation(String operationName) {
        this.startTime = System.currentTimeMillis();
    }

    public void endOperation(String operationName) {
        long elapsed = System.currentTimeMillis() - startTime;
        timeMonitor.append(operationName).append("耗时：").append(elapsed).append("。");
        timeElapsed += elapsed;
    }

    public void logFinalPerformance(String methodName, GetRoomListReqDto req, Logger log) {
        LogUtils.logPerformance(log, "政策合并耗时", timeMonitor.toString(),
                guid, timeElapsed, req.getDecryptedMemberId().toString(), req);
    }

    private String getAreaTimeMsg(long timeElapsed, boolean flag) {
        // 实现时间范围消息逻辑
        return String.valueOf(timeElapsed);
    }
}