package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.config.ApiResponse;
import com.tencent.wxcloudrun.config.MiniProgramIdentityFilter;
import com.tencent.wxcloudrun.dto.RecipeRequest;
import com.tencent.wxcloudrun.dto.RecipeStatusRequest;
import com.tencent.wxcloudrun.service.RecipeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

  private final RecipeService recipeService;

  public RecipeController(RecipeService recipeService) {
    this.recipeService = recipeService;
  }

  @GetMapping
  public ApiResponse list(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) String category,
      @RequestParam(defaultValue = "active") String status,
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "20") int pageSize) {
    return ApiResponse.ok(recipeService.findPage(openid, status, keyword, category, page, pageSize));
  }

  @GetMapping("/{id}")
  public ApiResponse get(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @PathVariable Long id) {
    return ApiResponse.ok(recipeService.get(openid, id));
  }

  @PostMapping
  public ApiResponse create(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @RequestBody RecipeRequest request) {
    return ApiResponse.ok(recipeService.create(openid, request));
  }

  @PutMapping("/{id}")
  public ApiResponse update(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @PathVariable Long id, @RequestBody RecipeRequest request) {
    return ApiResponse.ok(recipeService.update(openid, id, request));
  }

  @RequestMapping(value = "/{id}/status", method = {RequestMethod.PATCH, RequestMethod.POST})
  public ApiResponse updateStatus(@RequestAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE) String openid,
      @PathVariable Long id, @RequestBody RecipeStatusRequest request) {
    return ApiResponse.ok(recipeService.updateStatus(openid, id, request.getStatus(), request.getRevision()));
  }
}
