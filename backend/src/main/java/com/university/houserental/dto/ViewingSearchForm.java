package com.university.houserental.dto;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class ViewingSearchForm {
    private String title;
    private String district;
    private String tenantName;
    private String status;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate from;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate to;
    private int page = 0;
    private int size = 10;
    private String order = "newest";
    private String secondary = "none";

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getFrom() { return from; }
    public void setFrom(LocalDate from) { this.from = from; }
    public LocalDate getTo() { return to; }
    public void setTo(LocalDate to) { this.to = to; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public String getOrder() { return order; }
    public void setOrder(String order) { this.order = order; }
    public String getSecondary() { return secondary; }
    public void setSecondary(String secondary) { this.secondary = secondary; }
}
