package com.university.houserental.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewForm {
    @NotNull(message = "Chọn số sao")
    @Min(value = 1, message = "Số sao phải từ 1 đến 5")
    @Max(value = 5, message = "Số sao phải từ 1 đến 5")
    private Integer rating;
    @Min(value = 1, message = "Điểm sạch sẽ phải từ 1 đến 5")
    @Max(value = 5, message = "Điểm sạch sẽ phải từ 1 đến 5")
    private Integer cleanliness;
    @Min(value = 1, message = "Điểm chính xác phải từ 1 đến 5")
    @Max(value = 5, message = "Điểm chính xác phải từ 1 đến 5")
    private Integer accuracy;

    @NotBlank(message = "Nhập nội dung nhận xét")
    @Size(max = 1500, message = "Nhận xét tối đa 1500 ký tự")
    private String comment = "";

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public Integer getCleanliness() { return cleanliness; }
    public void setCleanliness(Integer cleanliness) { this.cleanliness = cleanliness; }
    public Integer getAccuracy() { return accuracy; }
    public void setAccuracy(Integer accuracy) { this.accuracy = accuracy; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
