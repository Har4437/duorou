package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.Recipe;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecipesMapper {

  Recipe findById(@Param("openid") String openid, @Param("id") Long id);

  List<Recipe> findPage(@Param("openid") String openid, @Param("status") String status,
      @Param("keyword") String keyword, @Param("category") String category,
      @Param("offset") int offset, @Param("pageSize") int pageSize);

  int count(@Param("openid") String openid, @Param("status") String status,
      @Param("keyword") String keyword, @Param("category") String category);

  List<Recipe> findActiveByIds(@Param("openid") String openid, @Param("ids") List<Long> ids);

  int insert(Recipe recipe);

  int update(@Param("recipe") Recipe recipe, @Param("expectedRevision") Integer expectedRevision);

  int updateStatus(@Param("openid") String openid, @Param("id") Long id,
      @Param("status") String status, @Param("expectedRevision") Integer expectedRevision);
}
