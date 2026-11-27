package com.tencent.wxcloudrun.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SaveMenuRequest {

  private List<Long> recipeIds = new ArrayList<>();
  private Integer expectedRevision;
}
