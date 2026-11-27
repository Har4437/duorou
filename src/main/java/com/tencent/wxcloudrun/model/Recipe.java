package com.tencent.wxcloudrun.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Recipe {

  private Long id;
  @JsonIgnore private String openid;
  private String name;
  private String category;
  private Integer prepMinutes;
  private String ingredients;
  private String steps;
  private String description;
  private List<String> tags = new ArrayList<>();
  private String coverFileId;
  private String status;
  private Integer revision;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  @JsonIgnore private String tagsJson;
}
