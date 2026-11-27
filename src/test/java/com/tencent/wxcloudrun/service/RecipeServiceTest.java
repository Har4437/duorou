package com.tencent.wxcloudrun.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tencent.wxcloudrun.dao.RecipesMapper;
import com.tencent.wxcloudrun.dto.RecipeRequest;
import com.tencent.wxcloudrun.exception.BusinessException;
import com.tencent.wxcloudrun.model.Recipe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

  @Mock private RecipesMapper recipesMapper;

  @Test
  void rejectsBlankRecipeNameBeforeWriting() {
    RecipeService service = new RecipeService(recipesMapper, new ObjectMapper());
    RecipeRequest request = validRequest();
    request.setName("   ");

    BusinessException error = assertThrows(BusinessException.class, () -> service.create("user-a", request));

    assertEquals(400, error.getStatus());
    verify(recipesMapper, never()).insert(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void rejectsFractionalPrepTimeBeforeWriting() {
    RecipeService service = new RecipeService(recipesMapper, new ObjectMapper());
    RecipeRequest request = validRequest();
    request.setPrepMinutes(12.5);

    BusinessException error = assertThrows(BusinessException.class, () -> service.create("user-a", request));

    assertEquals(400, error.getStatus());
    verify(recipesMapper, never()).insert(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void rejectsPageNumberThatWouldOverflowOffset() {
    RecipeService service = new RecipeService(recipesMapper, new ObjectMapper());

    BusinessException error = assertThrows(BusinessException.class,
        () -> service.findPage("user-a", "active", "", null, Integer.MAX_VALUE, 20));

    assertEquals(400, error.getStatus());
    verify(recipesMapper, never()).findPage(org.mockito.ArgumentMatchers.anyString(),
        org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(),
        org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt());
  }

  @Test
  void trimsNameAndStartsRevisionAtOne() {
    RecipeService service = new RecipeService(recipesMapper, new ObjectMapper());
    RecipeRequest request = validRequest();
    request.setName("  青椒土豆丝  ");

    service.create("user-a", request);

    ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
    verify(recipesMapper).insert(captor.capture());
    assertEquals("user-a", captor.getValue().getOpenid());
    assertEquals("青椒土豆丝", captor.getValue().getName());
    assertEquals("active", captor.getValue().getStatus());
    assertEquals(1, captor.getValue().getRevision());
  }

  private RecipeRequest validRequest() {
    RecipeRequest request = new RecipeRequest();
    request.setName("青椒土豆丝");
    request.setCategory("素菜");
    return request;
  }
}
