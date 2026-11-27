package com.tencent.wxcloudrun.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.dao.RecipesMapper;
import com.tencent.wxcloudrun.dto.PageResult;
import com.tencent.wxcloudrun.dto.RecipeRequest;
import com.tencent.wxcloudrun.exception.BusinessException;
import com.tencent.wxcloudrun.model.Recipe;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class RecipeService {

  private static final List<String> CATEGORIES = Arrays.asList("荤菜", "素菜", "汤", "主食", "其他");
  private static final List<String> STATUSES = Arrays.asList("active", "archived");
  private final RecipesMapper recipesMapper;
  private final ObjectMapper objectMapper;

  public RecipeService(RecipesMapper recipesMapper, ObjectMapper objectMapper) {
    this.recipesMapper = recipesMapper;
    this.objectMapper = objectMapper;
  }

  public PageResult<Recipe> findPage(String openid, String status, String keyword, String category,
      int page, int pageSize) {
    String actualStatus = status == null || status.trim().isEmpty() ? "active" : status;
    if (!STATUSES.contains(actualStatus)) throw new BusinessException(400, "食谱状态无效");
    if (page < 1 || page > Integer.MAX_VALUE / 50 || pageSize < 1 || pageSize > 50) {
      throw new BusinessException(400, "分页参数无效");
    }
    if (category != null && !category.trim().isEmpty() && !CATEGORIES.contains(category)) {
      throw new BusinessException(400, "食谱分类无效");
    }
    String actualKeyword = keyword == null ? "" : keyword.trim();
    List<Recipe> items = recipesMapper.findPage(openid, actualStatus, actualKeyword,
        emptyToNull(category), (page - 1) * pageSize, pageSize);
    items.forEach(this::readTags);
    int total = recipesMapper.count(openid, actualStatus, actualKeyword, emptyToNull(category));
    return new PageResult<>(items, page, pageSize, total);
  }

  public Recipe get(String openid, Long id) {
    Recipe recipe = recipesMapper.findById(openid, id);
    if (recipe == null) throw new BusinessException(404, "食谱不存在");
    return readTags(recipe);
  }

  @Transactional
  public Recipe create(String openid, RecipeRequest request) {
    Recipe recipe = fromRequest(request);
    recipe.setOpenid(openid);
    recipe.setStatus("active");
    recipe.setRevision(1);
    recipesMapper.insert(recipe);
    return readTags(recipe);
  }

  @Transactional
  public Recipe update(String openid, Long id, RecipeRequest request) {
    if (request == null) throw new BusinessException(400, "食谱内容不能为空");
    Recipe existing = get(openid, id);
    if (request.getRevision() == null || !request.getRevision().equals(existing.getRevision())) {
      throw new BusinessException(409, "食谱已在其他设备更新，请重新加载");
    }
    Recipe recipe = fromRequest(request);
    recipe.setId(id);
    recipe.setOpenid(openid);
    recipe.setStatus(existing.getStatus());
    recipe.setRevision(existing.getRevision());
    if (recipesMapper.update(recipe, request.getRevision()) != 1) {
      throw new BusinessException(409, "食谱已在其他设备更新，请重新加载");
    }
    return get(openid, id);
  }

  @Transactional
  public Recipe updateStatus(String openid, Long id, String status, Integer revision) {
    if (!STATUSES.contains(status)) throw new BusinessException(400, "食谱状态无效");
    Recipe existing = get(openid, id);
    if (revision == null || !revision.equals(existing.getRevision())) {
      throw new BusinessException(409, "食谱已在其他设备更新，请重新加载");
    }
    if (recipesMapper.updateStatus(openid, id, status, revision) != 1) {
      throw new BusinessException(409, "食谱已在其他设备更新，请重新加载");
    }
    return get(openid, id);
  }

  private Recipe fromRequest(RecipeRequest request) {
    if (request == null) throw new BusinessException(400, "食谱内容不能为空");
    String name = request.getName() == null ? "" : request.getName().trim();
    if (name.isEmpty() || name.length() > 40) throw new BusinessException(400, "菜名须为 1–40 个字");
    if (!CATEGORIES.contains(request.getCategory())) throw new BusinessException(400, "食谱分类无效");
    Double prepMinutes = request.getPrepMinutes();
    if (prepMinutes != null && (!Double.isFinite(prepMinutes) || prepMinutes < 1 || prepMinutes > 600
        || prepMinutes != Math.floor(prepMinutes))) {
      throw new BusinessException(400, "单道耗时须为 1–600 的整数");
    }
    List<String> tags = request.getTags() == null ? Collections.<String>emptyList() : request.getTags();
    if (tags.size() > 8) throw new BusinessException(400, "标签最多 8 个");
    for (String tag : tags) {
      if (tag == null || tag.trim().isEmpty() || tag.trim().length() > 12) {
        throw new BusinessException(400, "每个标签须为 1–12 个字");
      }
    }
    if (length(request.getIngredients()) > 4000 || length(request.getSteps()) > 8000
        || length(request.getDescription()) > 500 || length(request.getCoverFileId()) > 1024) {
      throw new BusinessException(400, "食谱内容过长");
    }
    Recipe recipe = new Recipe();
    recipe.setName(name);
    recipe.setCategory(request.getCategory());
    recipe.setPrepMinutes(prepMinutes == null ? null : prepMinutes.intValue());
    recipe.setIngredients(defaultEmpty(request.getIngredients()));
    recipe.setSteps(defaultEmpty(request.getSteps()));
    recipe.setDescription(defaultEmpty(request.getDescription()));
    recipe.setTags(tags);
    recipe.setCoverFileId(emptyToNull(request.getCoverFileId()));
    try {
      recipe.setTagsJson(objectMapper.writeValueAsString(tags));
    } catch (JsonProcessingException e) {
      throw new BusinessException(400, "标签格式无效");
    }
    return recipe;
  }

  private Recipe readTags(Recipe recipe) {
    if (recipe == null) return null;
    if (recipe.getTagsJson() == null || recipe.getTagsJson().trim().isEmpty()) {
      recipe.setTags(Collections.<String>emptyList());
      return recipe;
    }
    try {
      recipe.setTags(objectMapper.readValue(recipe.getTagsJson(), new TypeReference<List<String>>() {}));
      return recipe;
    } catch (JsonProcessingException e) {
      recipe.setTags(Collections.<String>emptyList());
      return recipe;
    }
  }

  private int length(String value) {
    return value == null ? 0 : value.length();
  }

  private String defaultEmpty(String value) {
    return value == null ? "" : value.trim();
  }

  private String emptyToNull(String value) {
    return value == null || value.trim().isEmpty() ? null : value.trim();
  }
}
