package com.university.houserental.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationForm {
    @NotBlank(message = "Vui lòng nhập họ và tên") @Size(max = 120, message = "Họ và tên tối đa 120 ký tự")
    private String name;
    @NotBlank(message = "Vui lòng nhập email") @Email(message = "Email không đúng định dạng") @Size(max = 190, message = "Email tối đa 190 ký tự")
    private String email;
    @NotBlank(message = "Vui lòng nhập mật khẩu") @Size(min = 8, max = 72, message = "Mật khẩu cần từ 8 đến 72 ký tự")
    private String password;
    @NotBlank(message = "Vui lòng xác nhận mật khẩu") @Size(max = 72, message = "Mật khẩu xác nhận quá dài")
    private String confirmPassword;
    @NotBlank(message = "Vui lòng chọn vai trò") @Pattern(regexp = "TENANT|LANDLORD", message = "Vai trò không hợp lệ")
    private String role;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
