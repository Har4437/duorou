package com.tencent.wxcloudrun.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.dao.DailyMenusMapper;
import com.tencent.wxcloudrun.dao.RecipesMapper;
import com.tencent.wxcloudrun.dto.SaveMenuRequest;
import com.tencent.wxcloudrun.exception.BusinessException;
import com.tencent.wxcloudrun.model.DailyMenu;
import com.tencent.wxcloudrun.model.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DailyMenuServiceTest {

  @Mock private DailyMenusMapper menusMapper;
  @Mock private RecipesMapper recipesMapper;
  private DailyMenuService service;

  @BeforeEach
  void setUp() {
    service = new DailyMenuService(menusMapper, recipesMapper, new ObjectMapper());
  }

  @Test
  void rejectsEmptyMenuBeforeReadingRecipes() {
    SaveMenuRequest request = new SaveMenuRequest();
    request.setRecipeIds(Collections.<Long>emptyList());

    BusinessException error = assertThrows(BusinessException.class,
        () -> service.save("user-a", LocalDate.of(2026, 11, 13), "dinner", request));

    assertEquals(400, error.getStatus());
    verify(recipesMapper, never()).findActiveByIds(any(), any());
  }

  @Test
  void rejectsRepeatedRecipeIds() {
    SaveMenuRequest request = new SaveMenuRequest();
    request.setRecipeIds(Arrays.asList(4L, 4L));

    BusinessException error = assertThrows(BusinessException.class,
        () -> service.save("user-a", LocalDate.of(2026, 11, 13), "dinner", request));

    assertEquals(400, error.getStatus());
    verify(recipesMapper, never()).findActiveByIds(any(), any());
  }

  @Test
  void storesTextSnapshotFromOwnedActiveRecipes() {
    Recipe recipe = new Recipe();
    recipe.setId(4L);
    recipe.setName("青椒土豆丝");
    recipe.setCategory("素菜");
    recipe.setPrepMinutes(20);
    recipe.setIngredients("土豆、青椒");
    recipe.setSteps("切丝后翻炒");
    recipe.setTagsJson("[\"快手\"]");
    recipe.setCoverFileId("cloud://private-cover");
    when(menusMapper.findByMeal("user-a", LocalDate.of(2026, 11, 13), "dinner")).thenReturn(null);
    when(recipesMapper.findActiveByIds(eq("user-a"), eq(Collections.singletonList(4L))))
        .thenReturn(Collections.singletonList(recipe));

    DailyMenu saved = service.save("user-a", LocalDate.of(2026, 11, 13), "dinner",
        menuRequest(4L));

    ArgumentCaptor<DailyMenu> captor = ArgumentCaptor.forClass(DailyMenu.class);
    verify(menusMapper).insert(captor.capture());
    assertEquals(1, saved.getRevision());
    assertEquals("2026-11-13", saved.getMenuDate().toString());
    assertTrue(captor.getValue().getItemsJson().contains("青椒土豆丝"));
    assertTrue(captor.getValue().getItemsJson().contains("快手"));
    org.junit.jupiter.api.Assertions.assertFalse(captor.getValue().getItemsJson().contains("private-cover"));
  }

  @Test
  void refusesToOverwriteMenuFromAnOlderRevision() {
    Recipe recipe = new Recipe();
    recipe.setId(4L);
    recipe.setName("青椒土豆丝");
    when(recipesMapper.findActiveByIds(eq("user-a"), eq(Collections.singletonList(4L))))
        .thenReturn(Collections.singletonList(recipe));
    DailyMenu existing = new DailyMenu();
    existing.setRevision(3);
    existing.setItemsJson("[]");
    when(menusMapper.findByMeal("user-a", LocalDate.of(2026, 11, 13), "dinner")).thenReturn(existing);

    BusinessException error = assertThrows(BusinessException.class,
        () -> service.save("user-a", LocalDate.of(2026, 11, 13), "dinner", requestWithRevision(2)));

    assertEquals(409, error.getStatus());
    verify(menusMapper, never()).update(any(), any());
  }

  private SaveMenuRequest menuRequest(Long... ids) {
    SaveMenuRequest request = new SaveMenuRequest();
    request.setRecipeIds(Arrays.asList(ids));
    return request;
  }

  private SaveMenuRequest requestWithRevision(int revision) {
    SaveMenuRequest request = menuRequest(4L);
    request.setExpectedRevision(revision);
    return request;
  }
}
