package com.tencent.wxcloudrun.dao;

import com.tencent.wxcloudrun.model.DailyMenu;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MapperXmlTest {

  @Test
  void mapperStatementsLoadAndBindExpectedParameters() throws Exception {
    Configuration configuration = new Configuration();
    parse(configuration, "/mapper/RecipesMapper.xml");
    parse(configuration, "/mapper/DailyMenusMapper.xml");

    Map<String, Object> recipesParams = new HashMap<>();
    recipesParams.put("openid", "user-a");
    recipesParams.put("ids", Arrays.asList(1L, 2L));
    String recipeSql = configuration.getMappedStatement("com.tencent.wxcloudrun.dao.RecipesMapper.findActiveByIds")
        .getBoundSql(recipesParams).getSql();
    assertTrue(recipeSql.contains("openid = ?"));
    assertTrue(recipeSql.contains("FOR UPDATE"));

    Map<String, Object> menuParams = new HashMap<>();
    DailyMenu menu = new DailyMenu();
    menu.setOpenid("user-a");
    menuParams.put("menu", menu);
    menuParams.put("expectedRevision", 1);
    String updateSql = configuration.getMappedStatement("com.tencent.wxcloudrun.dao.DailyMenusMapper.update")
        .getBoundSql(menuParams).getSql();
    assertTrue(updateSql.contains("openid = ?"));
    assertTrue(updateSql.contains("revision = ?"));
  }

  private void parse(Configuration configuration, String resource) throws Exception {
    try (InputStream input = getClass().getResourceAsStream(resource)) {
      new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
    }
  }
}
