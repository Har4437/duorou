package com.tencent.wxcloudrun.dto;

import lombok.Data;

@Data
public class RecipeStatusRequest {

  private String status;
  private Integer revision;
}
