package com.tencent.wxcloudrun.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class DailyMenu {

  private Long id;
  @JsonIgnore private String openid;
  private LocalDate menuDate;
  private String mealType;
  private List<MenuItemSnapshot> items = new ArrayList<>();
  private Integer revision;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  @JsonIgnore private String itemsJson;
}
