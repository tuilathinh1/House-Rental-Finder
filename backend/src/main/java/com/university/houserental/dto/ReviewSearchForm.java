package com.university.houserental.dto;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class ReviewSearchForm {
    private String author;
    private String keyword;
    private Integer rating;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate from;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate to;
    private int page;
    private int size = 10;
    private String order = "newest";
    private String secondary = "none";
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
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
