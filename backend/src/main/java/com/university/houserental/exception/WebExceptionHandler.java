package com.university.houserental.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice(basePackages = "com.university.houserental.controller.web")
public class WebExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ModelAndView handleStatus(ResponseStatusException exception) {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(exception.getStatusCode());
        view.addObject("status", exception.getStatusCode().value());
        String reason = exception.getReason();
        if (reason == null && exception.getStatusCode().value() == HttpStatus.FORBIDDEN.value()) {
            reason = "Tài khoản của bạn không có quyền thực hiện thao tác này.";
        } else if (reason == null && exception.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
            reason = "Không tìm thấy nội dung bạn yêu cầu.";
        }
        view.addObject("detail", reason);
        return view;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView handleUploadSize() {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(HttpStatus.PAYLOAD_TOO_LARGE);
        view.addObject("status", 413);
        view.addObject("detail", "Ảnh tải lên vượt quá 2 MB. Vui lòng chọn ảnh nhỏ hơn.");
        return view;
    }
}
