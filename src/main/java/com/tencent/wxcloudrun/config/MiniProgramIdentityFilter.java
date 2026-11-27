package com.tencent.wxcloudrun.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class MiniProgramIdentityFilter extends OncePerRequestFilter {

  public static final String OPENID_ATTRIBUTE = "miniProgramOpenId";
  private final ObjectMapper objectMapper;
  private final String localOpenId;

  public MiniProgramIdentityFilter(ObjectMapper objectMapper,
      @Value("${app.miniprogram.local-openid:}") String localOpenId) {
    this.objectMapper = objectMapper;
    this.localOpenId = localOpenId;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    String prefix = request.getContextPath();
    String recipesPath = prefix + "/api/recipes";
    String menusPath = prefix + "/api/menus";
    return !(path.equals(recipesPath) || path.startsWith(recipesPath + "/")
        || path.equals(menusPath) || path.startsWith(menusPath + "/"));
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String openid = request.getHeader("X-WX-OPENID");
    if (openid == null || openid.trim().isEmpty()) {
      openid = localOpenId;
    }
    if (openid == null || openid.trim().isEmpty()) {
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.setContentType("application/json;charset=UTF-8");
      objectMapper.writeValue(response.getWriter(), ApiResponse.error(401, "无法识别微信用户，请重新打开小程序"));
      return;
    }
    request.setAttribute(OPENID_ATTRIBUTE, openid.trim());
    chain.doFilter(request, response);
  }
}
