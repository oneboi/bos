package com.oneboi.websockettest.utils;
public class Timer {
    // 用来记录每个动作的开始时间
    private long startTime;
    private long duration;
    private boolean isEnded = false;
    // 构造方法，初始化开始时间
    private Timer() {
        this.startTime = System.currentTimeMillis();
    }

    // 静态方法获取Timer实例
    public static Timer begin() {
        return new Timer();
    }

    // 结束计时并返回用时信息
    public long end() {
        isEnded = true;
        long endTime = System.currentTimeMillis();
        duration = endTime - startTime;
        isEnded = true;
        return duration;
    }

    public long getDuration() {
        if (!isEnded) end();
        return duration;
    }

    public String getDurationString() {
        if (!isEnded)end();
        return formatDuration(duration);
    }

    public long getStartTime() {
        return startTime;
    }

    private static String formatDuration(long durationInMillis) {
        if (durationInMillis >= 3600000) {  // 大于或等于 1 小时（3600000 毫秒）
            double hours = (double) durationInMillis / 3600000;
            return String.format("%.2f h", hours);  // 保留两位小数
        } else if (durationInMillis >= 60000) {  // 大于或等于 1 分钟（60000 毫秒）
            double minutes = (double)durationInMillis / 60000;
            return String.format("%.2f m", minutes);  // 保留两位小数
        } else if (durationInMillis >= 1000) {  // 大于或等于 1 秒（1000 毫秒）
            double seconds = (double) durationInMillis / 1000;
            return String.format("%.2f s", seconds);  // 保留两位小数
        } else {  // 小于 1 秒
            return String.format("%s ms", durationInMillis);  // 保留两位小数
        }
    }

    @Override
    public String toString() {
        return "Timer{" +
                "startTime=" + startTime +
                ", duration=" + duration +
                '}';
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public boolean isEnded() {
        return isEnded;
    }

    public void setEnded(boolean ended) {
        isEnded = ended;
    }
}
