package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.config.MiniProgramIdentityFilter;
import com.tencent.wxcloudrun.dto.SaveMenuRequest;
import com.tencent.wxcloudrun.service.DailyMenuService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/menus")
public class DailyMenuController {

  private final DailyMenuService dailyMenuService;

  public DailyMenuController(DailyMenuService dailyMenuService) {
    this.dailyMenuService = dailyMenuService;
  }

  @GetMapping
  public ApiResponse recent(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @RequestParam(defaultValue = "10") int limit) {
    return ApiResponse.ok(dailyMenuService.findRecent(openid, limit));
  }

  @GetMapping("/{date}/{mealType}")
  public ApiResponse get(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @PathVariable String mealType) {
    return ApiResponse.ok(dailyMenuService.get(openid, date, mealType));
  }

  @PutMapping("/{date}/{mealType}")
  public ApiResponse save(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @PathVariable String mealType, @RequestBody SaveMenuRequest request) {
    return ApiResponse.ok(dailyMenuService.save(openid, date, mealType, request));
  }

  @DeleteMapping("/{date}/{mealType}")
  public ApiResponse delete(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @PathVariable String mealType,
      @RequestParam(required = false) Integer expectedRevision) {
    dailyMenuService.delete(openid, date, mealType, expectedRevision);
    return ApiResponse.ok(null);
  }
}
