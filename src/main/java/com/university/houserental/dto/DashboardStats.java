package com.university.houserental.dto;

public record DashboardStats(long accounts, long available, long archived,
                             long pending, long confirmed, long declined, long cancelled, long expired) {
    public long chartTotal() {
        return Math.max(1, pending + confirmed + declined + cancelled + expired);
    }
}
