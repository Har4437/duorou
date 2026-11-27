package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.dto.RecipeStatusRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class RecipeControllerTest {

  @Test
  void statusUpdateAcceptsPatchAndPostForLocalMiniProgramRequests() throws Exception {
    Method method = RecipeController.class.getMethod(
        "updateStatus", String.class, Long.class, RecipeStatusRequest.class);

    assertArrayEquals(new RequestMethod[] {RequestMethod.PATCH, RequestMethod.POST},
        method.getAnnotation(RequestMapping.class).method());
  }
}
