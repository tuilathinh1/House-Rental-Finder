package com.university.houserental.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ListingForm {
    @NotBlank @Size(max=160) private String title;
    @Pattern(regexp="ROOM|APARTMENT|HOUSE|OTHER") private String category = "OTHER";
    @NotBlank @Size(max=120) private String district;
    @Size(max=120) private String province;
    @Size(max=120) private String ward;
    @NotBlank @Size(max=250) private String address;
    @NotNull @DecimalMin("1") @Digits(integer=14, fraction=0) private BigDecimal monthlyRent;
    @NotNull @Min(0) @Max(100) private Integer bedrooms;
    @NotNull @Min(1) @Max(100000) private Integer area;
    @NotBlank @Size(max=3000) private String description;
    @Size(max=20) private List<Long> amenityIds = new ArrayList<>();

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public void setTitle(String title) { this.title = title; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }
    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }
    public Integer getArea() { return area; }
    public void setArea(Integer area) { this.area = area; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Long> getAmenityIds() { return amenityIds; }
    public void setAmenityIds(List<Long> amenityIds) { this.amenityIds = amenityIds; }
}
