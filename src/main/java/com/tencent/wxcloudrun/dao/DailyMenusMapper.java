package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.DailyMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DailyMenusMapper {

  DailyMenu findByMeal(@Param("openid") String openid, @Param("menuDate") LocalDate menuDate,
      @Param("mealType") String mealType);

  List<DailyMenu> findRecent(@Param("openid") String openid, @Param("limit") int limit);

  int insert(DailyMenu menu);

  int update(@Param("menu") DailyMenu menu, @Param("expectedRevision") Integer expectedRevision);

  int delete(@Param("openid") String openid, @Param("menuDate") LocalDate menuDate,
      @Param("mealType") String mealType, @Param("expectedRevision") Integer expectedRevision);
}
