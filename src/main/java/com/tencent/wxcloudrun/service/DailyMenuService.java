package com.tencent.wxcloudrun.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.dao.DailyMenusMapper;
import com.tencent.wxcloudrun.dao.RecipesMapper;
import com.tencent.wxcloudrun.dto.SaveMenuRequest;
import com.tencent.wxcloudrun.exception.BusinessException;
import com.tencent.wxcloudrun.model.DailyMenu;
import com.tencent.wxcloudrun.model.MenuItemSnapshot;
import com.tencent.wxcloudrun.model.Recipe;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
public class DailyMenuService {

  private static final List<String> MEALS = Arrays.asList("lunch", "dinner");
  private final DailyMenusMapper menusMapper;
  private final RecipesMapper recipesMapper;
  private final ObjectMapper objectMapper;

  public DailyMenuService(DailyMenusMapper menusMapper, RecipesMapper recipesMapper, ObjectMapper objectMapper) {
    this.menusMapper = menusMapper;
    this.recipesMapper = recipesMapper;
    this.objectMapper = objectMapper;
  }

  public DailyMenu get(String openid, LocalDate date, String mealType) {
    validateMeal(mealType);
    return readItems(menusMapper.findByMeal(openid, date, mealType));
  }

  public List<DailyMenu> findRecent(String openid, int limit) {
    if (limit < 1 || limit > 20) throw new BusinessException(400, "历史菜单数量无效");
    List<DailyMenu> items = menusMapper.findRecent(openid, limit);
    items.forEach(this::readItems);
    return items;
  }

  @Transactional
  public DailyMenu save(String openid, LocalDate date, String mealType, SaveMenuRequest request) {
    validateMeal(mealType);
    if (request == null || request.getRecipeIds() == null || request.getRecipeIds().isEmpty()
        || request.getRecipeIds().size() > 6) {
      throw new BusinessException(400, "每餐须选择 1–6 道菜");
    }
    List<Long> ids = request.getRecipeIds();
    if (ids.contains(null) || new HashSet<>(ids).size() != ids.size()) {
      throw new BusinessException(400, "不能重复选择同一道菜");
    }
    List<Recipe> recipes = recipesMapper.findActiveByIds(openid, ids);
    if (recipes.size() != ids.size()) {
      throw new BusinessException(409, "部分食谱已归档或不可用，请重新选菜");
    }
    Map<Long, Recipe> byId = new HashMap<>();
    for (Recipe recipe : recipes) byId.put(recipe.getId(), readTags(recipe));
    List<MenuItemSnapshot> snapshots = new ArrayList<>();
    for (Long id : ids) {
      Recipe recipe = byId.get(id);
      if (recipe == null) throw new BusinessException(409, "部分食谱已归档或不可用，请重新选菜");
      snapshots.add(snapshot(recipe));
    }
    DailyMenu existing = menusMapper.findByMeal(openid, date, mealType);
    DailyMenu menu = new DailyMenu();
    menu.setOpenid(openid);
    menu.setMenuDate(date);
    menu.setMealType(mealType);
    menu.setItems(snapshots);
    try {
      menu.setItemsJson(objectMapper.writeValueAsString(snapshots));
    } catch (JsonProcessingException e) {
      throw new BusinessException(500, "菜单保存失败");
    }
    if (existing == null) {
      if (request.getExpectedRevision() != null) {
        throw new BusinessException(409, "菜单已变化，请重新加载");
      }
      menu.setRevision(1);
      try {
        menusMapper.insert(menu);
      } catch (DuplicateKeyException e) {
        throw new BusinessException(409, "该日期餐次已有菜单，请重新加载");
      }
      return menu;
    }
    if (request.getExpectedRevision() == null || !request.getExpectedRevision().equals(existing.getRevision())) {
      throw new BusinessException(409, "菜单已在其他设备更新，请重新加载");
    }
    menu.setRevision(existing.getRevision() + 1);
    if (menusMapper.update(menu, request.getExpectedRevision()) != 1) {
      throw new BusinessException(409, "菜单已在其他设备更新，请重新加载");
    }
    menu.setId(existing.getId());
    menu.setCreatedAt(existing.getCreatedAt());
    return menu;
  }

  @Transactional
  public void delete(String openid, LocalDate date, String mealType, Integer expectedRevision) {
    validateMeal(mealType);
    if (expectedRevision == null || expectedRevision < 1) {
      throw new BusinessException(400, "缺少菜单版本信息，请重新加载");
    }
    DailyMenu existing = menusMapper.findByMeal(openid, date, mealType);
    if (existing == null) {
      return;
    }
    if (!expectedRevision.equals(existing.getRevision())) {
      throw new BusinessException(409, "菜单已在其他设备更新，请重新加载");
    }
    if (menusMapper.delete(openid, date, mealType, expectedRevision) != 1) {
      throw new BusinessException(409, "菜单已在其他设备更新，请重新加载");
    }
  }

  private void validateMeal(String mealType) {
    if (!MEALS.contains(mealType)) throw new BusinessException(400, "餐次须为 lunch 或 dinner");
  }

  private MenuItemSnapshot snapshot(Recipe recipe) {
    MenuItemSnapshot snapshot = new MenuItemSnapshot();
    snapshot.setRecipeId(recipe.getId());
    snapshot.setName(recipe.getName());
    snapshot.setCategory(recipe.getCategory());
    snapshot.setPrepMinutes(recipe.getPrepMinutes());
    snapshot.setIngredients(recipe.getIngredients());
    snapshot.setSteps(recipe.getSteps());
    snapshot.setDescription(recipe.getDescription());
    snapshot.setTags(recipe.getTags());
    return snapshot;
  }

  private Recipe readTags(Recipe recipe) {
    if (recipe.getTagsJson() == null || recipe.getTagsJson().trim().isEmpty()) {
      recipe.setTags(new ArrayList<String>());
      return recipe;
    }
    try {
      recipe.setTags(objectMapper.readValue(recipe.getTagsJson(), new TypeReference<List<String>>() {}));
    } catch (JsonProcessingException e) {
      recipe.setTags(new ArrayList<String>());
    }
    return recipe;
  }

  private DailyMenu readItems(DailyMenu menu) {
    if (menu == null) return null;
    if (menu.getItemsJson() == null || menu.getItemsJson().trim().isEmpty()) {
      menu.setItems(new ArrayList<MenuItemSnapshot>());
      return menu;
    }
    try {
      menu.setItems(objectMapper.readValue(menu.getItemsJson(), new TypeReference<List<MenuItemSnapshot>>() {}));
      return menu;
    } catch (JsonProcessingException e) {
      throw new BusinessException(500, "菜单数据无法读取");
    }
  }
}
