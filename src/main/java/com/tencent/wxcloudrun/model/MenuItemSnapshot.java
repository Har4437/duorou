package com.tencent.wxcloudrun.model;

import lombok.Data;

import java.util.List;

@Data
public class MenuItemSnapshot {

  private Long recipeId;
  private String name;
  private String category;
  private Integer prepMinutes;
  private String ingredients;
  private String steps;
  private String description;
  private List<String> tags;
}
