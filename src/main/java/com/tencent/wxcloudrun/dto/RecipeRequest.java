package com.tencent.wxcloudrun.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RecipeRequest {

  private String name;
  private String category;
  private Double prepMinutes;
  private String ingredients = "";
  private String steps = "";
  private String description = "";
  private List<String> tags = new ArrayList<>();
  private String coverFileId;
  private Integer revision;
}
