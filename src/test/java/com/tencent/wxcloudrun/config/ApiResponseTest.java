package com.tencent.wxcloudrun.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiResponseTest {

  @Test
  void errorResponseCarriesNonZeroCode() {
    ApiResponse response = ApiResponse.error(400, "参数错误");

    assertEquals(400, response.getCode());
    assertEquals("参数错误", response.getErrorMsg());
  }
}
